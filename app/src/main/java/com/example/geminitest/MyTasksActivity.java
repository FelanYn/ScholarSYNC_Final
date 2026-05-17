package com.example.geminitest;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import java.util.List;

public class MyTasksActivity extends AppCompatActivity {

    private LinearLayout academicsTaskContainer, researchesTaskContainer;
    private FirebaseRepository firebaseRepository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_tasks);

        firebaseRepository = new FirebaseRepository(this);
        academicsTaskContainer = findViewById(R.id.academicsTaskContainer);
        researchesTaskContainer = findViewById(R.id.researchesTaskContainer);

        findViewById(R.id.btnBack).setOnClickListener(v -> startActivity(new Intent(this, AllTasksActivity.class)));
        findViewById(R.id.btnNotification).setOnClickListener(v -> startActivity(new Intent(this, NotificationActivity.class)));
        findViewById(R.id.navCalendar).setOnClickListener(v -> startActivity(new Intent(this, CalendarActivity.class)));
        findViewById(R.id.navAddTask).setOnClickListener(v -> startActivity(new Intent(this, AddTaskActivity.class)));
        findViewById(R.id.navProfile).setOnClickListener(v -> startActivity(new Intent(this, UserInfoActivity.class)));
    }

    @Override
    protected void onResume() {
        super.onResume();
        SharedPreferences prefs = getSharedPreferences("ScholarSyncPrefs", MODE_PRIVATE);
        if (prefs.getBoolean("isSignedIn", false)) {
            prefs.edit().putString("lastScreen", "MyTasks").apply();
        }
        loadTasks();
    }

    private void loadTasks() {
        firebaseRepository.loadMyTasks(tasks -> {
            academicsTaskContainer.removeAllViews();
            researchesTaskContainer.removeAllViews();

            boolean hasAcademics = false;
            boolean hasResearches = false;

            for (Task task : tasks) {
                String displayInfo = (task.getNote() != null && !task.getNote().isEmpty()) ? task.getNote() : task.getTaskName();
                if (displayInfo == null || displayInfo.isEmpty()) continue;

                TextView tvNote = new TextView(this);
                tvNote.setText(displayInfo);
                tvNote.setTextColor(ContextCompat.getColor(this, R.color.white));
                tvNote.setTextSize(16);
                
                LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );
                params.setMargins(0, 8, 0, 16);
                tvNote.setLayoutParams(params);

                if ("Academics".equals(task.getCategory())) {
                    academicsTaskContainer.addView(tvNote);
                    hasAcademics = true;
                } else if ("Researches".equals(task.getCategory())) {
                    researchesTaskContainer.addView(tvNote);
                    hasResearches = true;
                }
            }

            if (!hasAcademics) addEmptyMessage(academicsTaskContainer, "No academic tasks added yet");
            if (!hasResearches) addEmptyMessage(researchesTaskContainer, "No research tasks added yet");
        });
    }

    private void addEmptyMessage(LinearLayout container, String message) {
        TextView tv = new TextView(this);
        tv.setText(message);
        tv.setTextColor(ContextCompat.getColor(this, R.color.white));
        tv.setTextSize(14);
        tv.setAlpha(0.6f);
        tv.setPadding(0, 8, 0, 16);
        container.addView(tv);
    }
}
