package com.example.geminitest;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.GridLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public class CalendarActivity extends AppCompatActivity {

    private TextView tvMonthYear;
    private GridLayout glCalendar;
    private Calendar currentCalendar = Calendar.getInstance();
    private Map<String, Set<String>> taskCategoriesMap = new HashMap<>();
    private FirebaseRepository firebaseRepository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_calendar);

        firebaseRepository = new FirebaseRepository(this);
        tvMonthYear = findViewById(R.id.tvMonthYear);
        glCalendar = findViewById(R.id.glCalendar);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        findViewById(R.id.btnNotification).setOnClickListener(v -> startActivity(new Intent(this, NotificationActivity.class)));
        
        findViewById(R.id.btnPrevMonth).setOnClickListener(v -> {
            currentCalendar.add(Calendar.MONTH, -1);
            updateCalendar();
        });

        findViewById(R.id.btnNextMonth).setOnClickListener(v -> {
            currentCalendar.add(Calendar.MONTH, 1);
            updateCalendar();
        });

        findViewById(R.id.navSnooze).setOnClickListener(v -> Toast.makeText(this, "Reminder calendar selected", Toast.LENGTH_SHORT).show());
        findViewById(R.id.navGrid).setOnClickListener(v -> startActivity(new Intent(this, AllTasksActivity.class)));
        findViewById(R.id.navProfile).setOnClickListener(v -> startActivity(new Intent(this, UserInfoActivity.class)));

        loadCalendarData();
    }

    @Override
    protected void onResume() {
        super.onResume();
        SharedPreferences prefs = getSharedPreferences("ScholarSyncPrefs", MODE_PRIVATE);
        if (prefs.getBoolean("isSignedIn", false)) {
            prefs.edit().putString("lastScreen", "Calendar").apply();
        }
        loadCalendarData();
    }

    private void loadCalendarData() {
        firebaseRepository.loadCalendarData(data -> {
            taskCategoriesMap.clear();
            if (data != null && !data.isEmpty()) {
                for (CalendarData event : data) {
                    if (event.getDueDate() != null) {
                        Set<String> categories = taskCategoriesMap.get(event.getDueDate());
                        if (categories == null) {
                            categories = new HashSet<>();
                            taskCategoriesMap.put(event.getDueDate(), categories);
                        }
                        categories.add(event.getCategory());
                    }
                }
            } else {
                // Fallback to local
                List<Task> localTasks = firebaseRepository.loadTasksLocally();
                for (Task task : localTasks) {
                    if (task.getDueDate() != null) {
                        Set<String> categories = taskCategoriesMap.get(task.getDueDate());
                        if (categories == null) {
                            categories = new HashSet<>();
                            taskCategoriesMap.put(task.getDueDate(), categories);
                        }
                        categories.add(task.getCategory());
                    }
                }
            }
            updateCalendar();
        });
    }

    private void updateCalendar() {
        SimpleDateFormat sdf = new SimpleDateFormat("MMMM yyyy", Locale.getDefault());
        tvMonthYear.setText(sdf.format(currentCalendar.getTime()));

        glCalendar.removeAllViews();

        Calendar cal = (Calendar) currentCalendar.clone();
        cal.set(Calendar.DAY_OF_MONTH, 1);
        int firstDayOfWeek = cal.get(Calendar.DAY_OF_WEEK) - 1;
        int daysInMonth = cal.getActualMaximum(Calendar.DAY_OF_MONTH);

        for (int i = 0; i < firstDayOfWeek; i++) {
            View emptyView = new View(this);
            GridLayout.LayoutParams params = new GridLayout.LayoutParams();
            params.width = 0;
            params.height = 1;
            params.columnSpec = GridLayout.spec(i, 1f);
            emptyView.setLayoutParams(params);
            glCalendar.addView(emptyView);
        }

        Calendar today = Calendar.getInstance();
        today.set(Calendar.HOUR_OF_DAY, 0);
        today.set(Calendar.MINUTE, 0);
        today.set(Calendar.SECOND, 0);
        today.set(Calendar.MILLISECOND, 0);

        SimpleDateFormat dateKeySdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());

        for (int i = 1; i <= daysInMonth; i++) {
            final int day = i;
            View view = LayoutInflater.from(this).inflate(R.layout.item_calendar_day, glCalendar, false);
            
            GridLayout.LayoutParams params = new GridLayout.LayoutParams();
            params.width = 0;
            params.columnSpec = GridLayout.spec((firstDayOfWeek + i - 1) % 7, 1f);
            view.setLayoutParams(params);

            TextView tvDay = view.findViewById(R.id.tvDay);
            View vTodayHighlight = view.findViewById(R.id.vTodayHighlight);
            View vMarkAcademic = view.findViewById(R.id.vMarkAcademic);
            View vMarkResearch = view.findViewById(R.id.vMarkResearch);

            tvDay.setText(String.valueOf(i));

            Calendar dayCal = (Calendar) currentCalendar.clone();
            dayCal.set(Calendar.DAY_OF_MONTH, day);
            dayCal.set(Calendar.HOUR_OF_DAY, 0);
            dayCal.set(Calendar.MINUTE, 0);
            dayCal.set(Calendar.SECOND, 0);
            dayCal.set(Calendar.MILLISECOND, 0);

            String dateKey = dateKeySdf.format(dayCal.getTime());

            if (dayCal.get(Calendar.YEAR) == today.get(Calendar.YEAR) &&
                dayCal.get(Calendar.MONTH) == today.get(Calendar.MONTH) &&
                dayCal.get(Calendar.DAY_OF_MONTH) == today.get(Calendar.DAY_OF_MONTH)) {
                vTodayHighlight.setVisibility(View.VISIBLE);
            }

            Set<String> categories = taskCategoriesMap.get(dateKey);
            if (categories != null) {
                if (categories.contains("Academics")) vMarkAcademic.setVisibility(View.VISIBLE);
                if (categories.contains("Researches")) vMarkResearch.setVisibility(View.VISIBLE);
            }

            view.setOnClickListener(v -> {
                if (dayCal.before(today)) {
                    Toast.makeText(CalendarActivity.this, "Cannot add tasks for past dates", Toast.LENGTH_SHORT).show();
                } else {
                    Intent intent = new Intent(CalendarActivity.this, AddTaskActivity.class);
                    intent.putExtra("selectedDate", dateKey);
                    intent.putExtra("openedFromCalendar", true);
                    startActivity(intent);
                }
            });

            glCalendar.addView(view);
        }
    }
}
