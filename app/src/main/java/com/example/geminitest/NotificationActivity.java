package com.example.geminitest;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class NotificationActivity extends AppCompatActivity {

    private LinearLayout llDynamicNotifs;
    private FirebaseRepository firebaseRepository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notification);

        firebaseRepository = new FirebaseRepository(this);
        llDynamicNotifs = findViewById(R.id.llDynamicNotifs);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        findViewById(R.id.btnInfo).setOnClickListener(v -> startActivity(new Intent(this, DeveloperInfoActivity.class)));

        animateStaticCards();
        setupBottomNavigation();
    }

    private void animateStaticCards() {
        final View card1 = findViewById(R.id.cardSystemSuccess);
        final View card2 = findViewById(R.id.cardUpcomingDeadline);
        final View card3 = findViewById(R.id.cardUrgentOverdue);

        if (card1 != null) {
            card1.setAlpha(0f);
            card1.setTranslationY(30f);
            card1.animate().alpha(1f).translationY(0f).setDuration(400).setStartDelay(100).start();
            setupCloseAction(findViewById(R.id.btnCloseSystemSuccess), card1, null);
        }
        if (card2 != null) {
            card2.setAlpha(0f);
            card2.setTranslationY(30f);
            card2.animate().alpha(1f).translationY(0f).setDuration(400).setStartDelay(250).start();
            setupCloseAction(findViewById(R.id.btnCloseUpcomingDeadline), card2, null);
        }
        if (card3 != null) {
            card3.setAlpha(0f);
            card3.setTranslationY(30f);
            card3.animate().alpha(1f).translationY(0f).setDuration(400).setStartDelay(400).start();
            setupCloseAction(findViewById(R.id.btnCloseUrgentOverdue), card3, null);
        }

        View btnAction1 = findViewById(R.id.btnActionSystemSuccess);
        if (btnAction1 != null) btnAction1.setOnClickListener(v -> startActivity(new Intent(this, MyTasksActivity.class)));
        
        View btnAction2 = findViewById(R.id.btnActionUpcomingDeadline);
        if (btnAction2 != null) btnAction2.setOnClickListener(v -> startActivity(new Intent(this, CalendarActivity.class)));
        
        View btnAction3 = findViewById(R.id.btnActionUrgentOverdue);
        if (btnAction3 != null) btnAction3.setOnClickListener(v -> startActivity(new Intent(this, AllTasksActivity.class)));
    }

    private void loadDynamicNotifications() {
        firebaseRepository.loadNotifications(notifications -> {
            llDynamicNotifs.removeAllViews();
            for (int i = 0; i < notifications.size(); i++) {
                addDynamicCard(notifications.get(i), i);
            }
        });
    }

    private void addDynamicCard(final NotificationData data, int index) {
        View card = LayoutInflater.from(this).inflate(R.layout.item_notification_dynamic, llDynamicNotifs, false);
        
        TextView tvTitle = card.findViewById(R.id.tvNotifTitle);
        TextView tvMsg = card.findViewById(R.id.tvNotifMsg);
        View btnClose = card.findViewById(R.id.btnCloseNotif);
        View btnAction = card.findViewById(R.id.btnNotifAction);

        tvTitle.setText(data.getTitle());
        tvMsg.setText(data.getMessage());

        card.setAlpha(0f);
        card.setTranslationY(30f);
        card.animate().alpha(1f).translationY(0f).setDuration(400).setStartDelay(100 + (long) index * 150).start();

        setupCloseAction(btnClose, card, data);

        btnAction.setOnClickListener(v -> {
            if ("MyTasks".equals(data.getTarget())) {
                startActivity(new Intent(NotificationActivity.this, MyTasksActivity.class));
            } else {
                startActivity(new Intent(NotificationActivity.this, AllTasksActivity.class));
            }
        });

        llDynamicNotifs.addView(card);
    }

    private void setupCloseAction(View closeBtn, final View card, final NotificationData data) {
        if (closeBtn != null && card != null) {
            closeBtn.setOnClickListener(v -> {
                card.animate().alpha(0f).setDuration(300).setListener(new AnimatorListenerAdapter() {
                    @Override
                    public void onAnimationEnd(Animator animation) {
                        card.setVisibility(View.GONE);
                        if (data != null) {
                            firebaseRepository.dismissNotification(data.getNotificationId());
                        }
                    }
                }).start();
            });
        }
    }

    private void setupBottomNavigation() {
        findViewById(R.id.navCalendar).setOnClickListener(v -> startActivity(new Intent(this, CalendarActivity.class)));
        findViewById(R.id.navGrid).setOnClickListener(v -> startActivity(new Intent(this, AllTasksActivity.class)));
        findViewById(R.id.navProfile).setOnClickListener(v -> startActivity(new Intent(this, UserInfoActivity.class)));
    }

    @Override
    protected void onResume() {
        super.onResume();
        SharedPreferences prefs = getSharedPreferences("ScholarSyncPrefs", MODE_PRIVATE);
        if (prefs.getBoolean("isSignedIn", false)) {
            prefs.edit().putString("lastScreen", "Notification").apply();
        }
        checkAndGenerateDailyNotifications();
        loadDynamicNotifications();
    }

    private void checkAndGenerateDailyNotifications() {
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
}
