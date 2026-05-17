package com.example.geminitest;

import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

public class AllTasksActivity extends AppCompatActivity {

    private LinearLayout llTasksContainer;
    private FirebaseRepository firebaseRepository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_all_tasks);

        firebaseRepository = new FirebaseRepository(this);
        llTasksContainer = findViewById(R.id.llTasksContainer);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        findViewById(R.id.navCalendar).setOnClickListener(v -> startActivity(new Intent(this, CalendarActivity.class)));
        findViewById(R.id.navHome).setOnClickListener(v -> startActivity(new Intent(this, MyTasksActivity.class)));
        findViewById(R.id.navProfile).setOnClickListener(v -> startActivity(new Intent(this, UserInfoActivity.class)));

        View bell = findViewById(R.id.ivNotificationBell);
        if (bell != null) {
            bell.setOnClickListener(v -> {
                Intent intent = new Intent(AllTasksActivity.this, NotificationActivity.class);
                startActivity(intent);
            });
        }

        loadTasks();
    }

    @Override
    protected void onResume() {
        super.onResume();
        SharedPreferences prefs = getSharedPreferences("ScholarSyncPrefs", MODE_PRIVATE);
        if (prefs.getBoolean("isSignedIn", false)) {
            prefs.edit().putString("lastScreen", "AllTasks").apply();
        }
        loadTasks();
    }

    private void loadTasks() {
        firebaseRepository.loadAllTasks(tasks -> {
            llTasksContainer.removeAllViews();
            if (tasks.isEmpty()) {
                TextView tvEmpty = new TextView(this);
                tvEmpty.setText("No tasks added yet");
                tvEmpty.setTextColor(ContextCompat.getColor(this, R.color.white));
                tvEmpty.setTextSize(18);
                tvEmpty.setPadding(0, 50, 0, 0);
                llTasksContainer.addView(tvEmpty);
            } else {
                for (Task task : tasks) {
                    addTaskView(task);
                }
            }
        });
    }

    private void addTaskView(final Task task) {
        View view = LayoutInflater.from(this).inflate(R.layout.item_task, llTasksContainer, false);
        
        CheckBox cbTask = view.findViewById(R.id.cbTask);
        TextView tvName = view.findViewById(R.id.tvTaskName);
        TextView tvNote = view.findViewById(R.id.tvTaskNote);
        TextView tvDate = view.findViewById(R.id.tvTaskDate);
        ImageView btnDelete = view.findViewById(R.id.btnDeleteTask);

        tvName.setText(task.getTaskName());
        cbTask.setChecked(task.isCompleted());
        
        if (task.getNote() != null && !task.getNote().isEmpty()) {
            tvNote.setText(task.getNote());
            tvNote.setVisibility(View.VISIBLE);
        }

        String info = "Category: " + task.getCategory();
        if (task.getDueDate() != null) info += " | Due: " + task.getDueDate();
        tvDate.setText(info);

        cbTask.setOnCheckedChangeListener((buttonView, isChecked) -> {
            firebaseRepository.updateTaskCompletedEverywhere(task.getTaskId(), isChecked);
        });

        btnDelete.setOnClickListener(v -> showDeleteConfirmation(task.getTaskId()));

        llTasksContainer.addView(view);
    }

    private void showDeleteConfirmation(final String taskId) {
        new AlertDialog.Builder(this)
                .setTitle("Remove Task")
                .setMessage("Are you sure you want to remove this task?")
                .setPositiveButton("Remove", (dialog, which) -> {
                    firebaseRepository.deleteTaskEverywhere(taskId, success -> {
                        loadTasks();
                        Toast.makeText(AllTasksActivity.this, "Task removed", Toast.LENGTH_SHORT).show();
                    });
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
