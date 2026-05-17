package com.example.geminitest;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class AddTaskActivity extends AppCompatActivity {

    private EditText etTaskName, etNote;
    private Spinner spTaskCategory;
    private String selectedDueDate;
    private boolean openedFromCalendar = false;
    private FirebaseRepository firebaseRepository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_task);

        firebaseRepository = new FirebaseRepository(this);

        etTaskName = findViewById(R.id.etTaskName);
        spTaskCategory = findViewById(R.id.spTaskCategory);
        etNote = findViewById(R.id.etNote);

        String[] categories = {"Academics", "Researches"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, categories);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spTaskCategory.setAdapter(adapter);

        Intent intent = getIntent();
        if (intent != null) {
            selectedDueDate = intent.getStringExtra("selectedDate");
            openedFromCalendar = intent.getBooleanExtra("openedFromCalendar", false);
        }

        if (selectedDueDate == null) {
            selectedDueDate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Calendar.getInstance().getTime());
        }

        View btnBack = findViewById(R.id.btnBack);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        View btnNotification = findViewById(R.id.btnNotification);
        if (btnNotification != null) {
            btnNotification.setOnClickListener(v -> startActivity(new Intent(this, NotificationActivity.class)));
        }

        View btnSaveTask = findViewById(R.id.btnSaveTask);
        if (btnSaveTask != null) {
            btnSaveTask.setOnClickListener(v -> saveTask());
        }

        View btnFolderSave = findViewById(R.id.btnFolderSave);
        if (btnFolderSave != null) {
            btnFolderSave.setOnClickListener(v -> saveTask());
        }
        
        findViewById(R.id.navCalendar).setOnClickListener(v -> startActivity(new Intent(this, CalendarActivity.class)));
        findViewById(R.id.navGrid).setOnClickListener(v -> startActivity(new Intent(this, AllTasksActivity.class)));
        findViewById(R.id.navProfile).setOnClickListener(v -> startActivity(new Intent(this, UserInfoActivity.class)));
    }

    @Override
    protected void onResume() {
        super.onResume();
        SharedPreferences prefs = getSharedPreferences("ScholarSyncPrefs", MODE_PRIVATE);
        if (prefs.getBoolean("isSignedIn", false)) {
            prefs.edit().putString("lastScreen", "AddTask").apply();
        }
    }

    private void saveTask() {
        String taskName = etTaskName.getText().toString().trim();
        String category = spTaskCategory.getSelectedItem().toString();
        String note = etNote.getText().toString().trim();

        if (taskName.isEmpty()) {
            Toast.makeText(this, "Please enter task name", Toast.LENGTH_SHORT).show();
            return;
        }

        String createdTime = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Calendar.getInstance().getTime());
        
        Task newTask = new Task(null, null, taskName, note, category, createdTime, selectedDueDate, false);
        firebaseRepository.saveTaskEverywhere(newTask);

        if (openedFromCalendar) {
            Intent intent = new Intent(this, CalendarActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
        } else {
            Intent intent = new Intent(this, MyTasksActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
        }
        finish();
    }
}
