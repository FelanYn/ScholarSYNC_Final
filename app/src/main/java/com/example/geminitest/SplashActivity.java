package com.example.geminitest;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class SplashActivity extends AppCompatActivity {

    private FirebaseRepository firebaseRepository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        firebaseRepository = new FirebaseRepository(this);

        View loadingIndicator = findViewById(R.id.loadingIndicator);
        if (loadingIndicator != null) {
            loadingIndicator.setVisibility(View.VISIBLE);
        }

        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                generateDailyNotifications();
                checkSessionAndNavigate();
            }
        }, 2000);
    }

    private void generateDailyNotifications() {
        SharedPreferences prefs = getSharedPreferences("ScholarSyncPrefs", MODE_PRIVATE);
        String today = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Calendar.getInstance().getTime());
        String lastNotifDate = prefs.getString("lastNotificationDate", "");

        if (!today.equals(lastNotifDate)) {
            List<Task> taskList = firebaseRepository.loadTasksLocally();
            if (taskList != null) {
                for (Task task : taskList) {
                    if (today.equals(task.getDueDate()) && !task.isCompleted()) {
                        NotificationData newNotif = new NotificationData(
                                null, null, task.getTaskId(), "Task Reminder",
                                "Today's Task Reminder", task.getCategory() + ": " + task.getNote(),
                                "MyTasks", today, task.getDueDate(), today, false, false
                        );
                        firebaseRepository.saveNotification(newNotif);
                    }
                }
                prefs.edit().putString("lastNotificationDate", today).apply();
            }
        }
    }

    private void checkSessionAndNavigate() {
        SharedPreferences prefs = getSharedPreferences("ScholarSyncPrefs", MODE_PRIVATE);
        boolean rememberMe = prefs.getBoolean("rememberMe", false);
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();

        if (currentUser != null && rememberMe) {
            // Restore session
            Intent intent = new Intent(SplashActivity.this, UserInfoActivity.class);
            startActivity(intent);
        } else {
            // Must sign in
            Intent intent = new Intent(SplashActivity.this, MainActivity.class);
            startActivity(intent);
        }
        finish();
    }
}
