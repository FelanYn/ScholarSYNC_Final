package com.example.geminitest;

import android.content.Context;
import android.content.SharedPreferences;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class FirebaseRepository {

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    private Context context;
    private SharedPreferences prefs;
    private Gson gson;

    public FirebaseRepository(Context context) {
        this.context = context;
        this.mAuth = FirebaseAuth.getInstance();
        this.db = FirebaseFirestore.getInstance();
        this.prefs = context.getSharedPreferences("ScholarSyncPrefs", Context.MODE_PRIVATE);
        this.gson = new Gson();
    }

    public String getCurrentUid() {
        FirebaseUser user = mAuth.getCurrentUser();
        return user != null ? user.getUid() : null;
    }

    public void saveSignupData(String username, String email, boolean rememberMe) {
        String uid = getCurrentUid();
        String now = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Calendar.getInstance().getTime());

        Map<String, Object> data = new HashMap<>();
        data.put("uid", uid);
        data.put("username", username);
        data.put("email", email);
        data.put("loginProvider", "Email");
        data.put("createdAt", now);
        data.put("updatedAt", now);

        if (uid != null) {
            // users/{uid}
            db.collection("users").document(uid).set(data);

            // users/{uid}/signupData/main
            Map<String, Object> signupData = new HashMap<>(data);
            signupData.put("rememberMe", rememberMe);
            db.collection("users").document(uid).collection("signupData").document("main").set(signupData);

            // users/{uid}/profile/main
            saveProfileData(username, email, null);
        }

        saveSignupDataLocally(uid, username, email, rememberMe);
    }

    public void saveProfileData(String username, String email, String profileImageUri) {
        String uid = getCurrentUid();
        String now = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Calendar.getInstance().getTime());

        Map<String, Object> profile = new HashMap<>();
        profile.put("uid", uid);
        profile.put("username", username);
        profile.put("email", email);
        profile.put("profileImageUri", profileImageUri);
        profile.put("loginProvider", "Email");
        profile.put("createdAt", now);
        profile.put("updatedAt", now);

        if (uid != null) {
            db.collection("users").document(uid).collection("profile").document("main").set(profile)
                    .addOnFailureListener(e -> Toast.makeText(context, "Profile saved locally. Firebase sync failed.", Toast.LENGTH_SHORT).show());
        }
        
        SharedPreferences.Editor editor = prefs.edit();
        editor.putString("registeredUsername", username);
        editor.putString("registeredEmail", email);
        if (profileImageUri != null) editor.putString("profileImageUri", profileImageUri);
        editor.apply();
    }

    private void saveSignupDataLocally(String uid, String username, String email, boolean rememberMe) {
        SharedPreferences.Editor editor = prefs.edit();
        if (uid != null) editor.putString("firebaseUid", uid);
        editor.putString("registeredUsername", username);
        editor.putString("registeredEmail", email);
        editor.putBoolean("isRegistered", true);
        editor.putBoolean("isSignedIn", true);
        editor.putBoolean("rememberMe", rememberMe);
        editor.apply();
    }

    public void saveTaskEverywhere(Task task) {
        String uid = getCurrentUid();
        String taskId;

        if (uid != null) {
            DocumentReference docRef = db.collection("users").document(uid).collection("addNewTasks").document();
            taskId = docRef.getId();
            task.setTaskId(taskId);
            task.setUid(uid);

            Map<String, Object> taskMap = task.toMap();
            db.collection("users").document(uid).collection("addNewTasks").document(taskId).set(taskMap);
            db.collection("users").document(uid).collection("myTasks").document(taskId).set(taskMap);
            db.collection("users").document(uid).collection("allTasks").document(taskId).set(taskMap);
            
            // Calendar Data
            Map<String, Object> calData = new HashMap<>(taskMap);
            calData.put("calendarId", taskId);
            calData.put("color", task.getCategory().equals("Academics") ? "gold" : "pink");
            db.collection("users").document(uid).collection("calendarData").document(taskId).set(calData);
            
            Toast.makeText(context, "Task saved successfully", Toast.LENGTH_SHORT).show();
        } else {
            taskId = String.valueOf(System.currentTimeMillis());
            task.setTaskId(taskId);
            Toast.makeText(context, "Please sign in to sync with Firebase", Toast.LENGTH_SHORT).show();
        }

        saveTaskLocally(task);
    }

    private void saveTaskLocally(Task task) {
        String tasksJson = prefs.getString("tasksJson", "[]");
        Type type = new TypeToken<List<Task>>() {}.getType();
        List<Task> taskList = gson.fromJson(tasksJson, type);
        if (taskList == null) taskList = new ArrayList<>();
        taskList.add(task);
        prefs.edit().putString("tasksJson", gson.toJson(taskList)).apply();
    }

    public void loadMyTasks(OnTasksLoadedListener listener) {
        String uid = getCurrentUid();
        if (uid != null) {
            db.collection("users").document(uid).collection("myTasks").get()
                    .addOnSuccessListener(queryDocumentSnapshots -> {
                        List<Task> taskList = new ArrayList<>();
                        for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                            taskList.add(doc.toObject(Task.class));
                        }
                        prefs.edit().putString("tasksJson", gson.toJson(taskList)).apply();
                        listener.onTasksLoaded(taskList);
                    })
                    .addOnFailureListener(e -> listener.onTasksLoaded(loadTasksLocally()));
        } else {
            listener.onTasksLoaded(loadTasksLocally());
        }
    }

    public void loadAllTasks(OnTasksLoadedListener listener) {
        String uid = getCurrentUid();
        if (uid != null) {
            db.collection("users").document(uid).collection("allTasks").get()
                    .addOnSuccessListener(queryDocumentSnapshots -> {
                        List<Task> taskList = new ArrayList<>();
                        for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                            taskList.add(doc.toObject(Task.class));
                        }
                        prefs.edit().putString("tasksJson", gson.toJson(taskList)).apply();
                        listener.onTasksLoaded(taskList);
                    })
                    .addOnFailureListener(e -> listener.onTasksLoaded(loadTasksLocally()));
        } else {
            listener.onTasksLoaded(loadTasksLocally());
        }
    }

    public List<Task> loadTasksLocally() {
        String tasksJson = prefs.getString("tasksJson", "[]");
        Type type = new TypeToken<List<Task>>() {}.getType();
        List<Task> list = gson.fromJson(tasksJson, type);
        return list != null ? list : new ArrayList<>();
    }

    public void updateTaskCompletedEverywhere(String taskId, boolean completed) {
        String uid = getCurrentUid();
        if (uid != null) {
            String now = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Calendar.getInstance().getTime());
            Map<String, Object> update = new HashMap<>();
            update.put("completed", completed);
            update.put("updatedAt", now);

            db.collection("users").document(uid).collection("addNewTasks").document(taskId).update(update);
            db.collection("users").document(uid).collection("myTasks").document(taskId).update(update);
            db.collection("users").document(uid).collection("allTasks").document(taskId).update(update);
            db.collection("users").document(uid).collection("calendarData").document(taskId).update("completed", completed);
        }
        updateTaskLocally(taskId, completed);
    }

    private void updateTaskLocally(String taskId, boolean completed) {
        List<Task> taskList = loadTasksLocally();
        for (Task t : taskList) {
            if (t.getTaskId() != null && t.getTaskId().equals(taskId)) {
                t.setCompleted(completed);
                break;
            }
        }
        prefs.edit().putString("tasksJson", gson.toJson(taskList)).apply();
    }

    public void deleteTaskEverywhere(String taskId, OnDeleteCompleteListener listener) {
        String uid = getCurrentUid();
        if (uid != null) {
            db.collection("users").document(uid).collection("addNewTasks").document(taskId).delete();
            db.collection("users").document(uid).collection("myTasks").document(taskId).delete();
            db.collection("users").document(uid).collection("allTasks").document(taskId).delete();
            db.collection("users").document(uid).collection("calendarData").document(taskId).delete()
                    .addOnCompleteListener(t -> {
                        deleteTaskLocally(taskId);
                        if (listener != null) listener.onDeleteComplete(t.isSuccessful());
                    });
        } else {
            deleteTaskLocally(taskId);
            if (listener != null) listener.onDeleteComplete(true);
        }
    }

    private void deleteTaskLocally(String taskId) {
        List<Task> taskList = loadTasksLocally();
        Task toRemove = null;
        for (Task t : taskList) {
            if (t.getTaskId() != null && t.getTaskId().equals(taskId)) {
                toRemove = t;
                break;
            }
        }
        if (toRemove != null) {
            taskList.remove(toRemove);
            prefs.edit().putString("tasksJson", gson.toJson(taskList)).apply();
        }
    }

    public void loadCalendarData(OnCalendarDataLoadedListener listener) {
        String uid = getCurrentUid();
        if (uid != null) {
            db.collection("users").document(uid).collection("calendarData").get()
                    .addOnSuccessListener(queryDocumentSnapshots -> {
                        List<CalendarData> list = new ArrayList<>();
                        for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                            list.add(doc.toObject(CalendarData.class));
                        }
                        listener.onCalendarDataLoaded(list);
                    })
                    .addOnFailureListener(e -> listener.onCalendarDataLoaded(null));
        } else {
            listener.onCalendarDataLoaded(null);
        }
    }

    public void saveNotification(NotificationData notification) {
        String uid = getCurrentUid();
        if (uid != null) {
            DocumentReference docRef = db.collection("users").document(uid).collection("notifications").document();
            notification.setNotificationId(docRef.getId());
            notification.setUid(uid);
            docRef.set(notification.toMap());
        }
        saveNotificationLocally(notification);
    }

    private void saveNotificationLocally(NotificationData notification) {
        String json = prefs.getString("notificationsJson", "[]");
        Type type = new TypeToken<List<NotificationData>>() {}.getType();
        List<NotificationData> list = gson.fromJson(json, type);
        if (list == null) list = new ArrayList<>();
        list.add(notification);
        prefs.edit().putString("notificationsJson", gson.toJson(list)).apply();
    }

    public void loadNotifications(OnNotificationsLoadedListener listener) {
        String uid = getCurrentUid();
        if (uid != null) {
            db.collection("users").document(uid).collection("notifications")
                    .whereEqualTo("dismissed", false)
                    .get()
                    .addOnSuccessListener(queryDocumentSnapshots -> {
                        List<NotificationData> list = new ArrayList<>();
                        for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                            list.add(doc.toObject(NotificationData.class));
                        }
                        prefs.edit().putString("notificationsJson", gson.toJson(list)).apply();
                        listener.onNotificationsLoaded(list);
                    })
                    .addOnFailureListener(e -> listener.onNotificationsLoaded(loadNotificationsLocally()));
        } else {
            listener.onNotificationsLoaded(loadNotificationsLocally());
        }
    }

    public List<NotificationData> loadNotificationsLocally() {
        String json = prefs.getString("notificationsJson", "[]");
        Type type = new TypeToken<List<NotificationData>>() {}.getType();
        List<NotificationData> list = gson.fromJson(json, type);
        return list != null ? list : new ArrayList<>();
    }

    public void dismissNotification(String notificationId) {
        String uid = getCurrentUid();
        if (uid != null) {
            db.collection("users").document(uid).collection("notifications").document(notificationId).update("dismissed", true);
        }
        dismissNotificationLocally(notificationId);
    }

    private void dismissNotificationLocally(String notificationId) {
        List<NotificationData> list = loadNotificationsLocally();
        for (NotificationData n : list) {
            if (n.getNotificationId() != null && n.getNotificationId().equals(notificationId)) {
                n.setDismissed(true);
                break;
            }
        }
        prefs.edit().putString("notificationsJson", gson.toJson(list)).apply();
    }

    public interface OnTasksLoadedListener {
        void onTasksLoaded(List<Task> tasks);
    }

    public interface OnCalendarDataLoadedListener {
        void onCalendarDataLoaded(List<CalendarData> data);
    }

    public interface OnNotificationsLoadedListener {
        void onNotificationsLoaded(List<NotificationData> notifications);
    }

    public interface OnDeleteCompleteListener {
        void onDeleteComplete(boolean success);
    }
}
