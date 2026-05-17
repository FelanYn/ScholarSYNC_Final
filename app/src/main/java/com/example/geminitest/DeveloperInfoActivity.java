package com.example.geminitest;

import android.os.Bundle;
import android.view.View;
import androidx.appcompat.app.AppCompatActivity;

import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class DeveloperInfoActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_developer_info);

        View btnBack = findViewById(R.id.btnBack);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        View btnContactMe = findViewById(R.id.btnContactMe);
        if (btnContactMe != null) {
            btnContactMe.setOnClickListener(v -> showContactDialog());
        }

        View navGrid = findViewById(R.id.navGrid);
        if (navGrid != null) {
            navGrid.setOnClickListener(v -> startActivity(new Intent(this, AllTasksActivity.class)));
        }

        View btnNotification = findViewById(R.id.btnNotification);
        if (btnNotification != null) {
            btnNotification.setOnClickListener(v -> startActivity(new Intent(this, NotificationActivity.class)));
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        SharedPreferences prefs = getSharedPreferences("ScholarSyncPrefs", MODE_PRIVATE);
        if (prefs.getBoolean("isSignedIn", false)) {
            prefs.edit().putString("lastScreen", "DeveloperInfo").apply();
        }
    }

    private void showContactDialog() {
        String email = "nethmina.liyanaarchchi@gmail.com";
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Contact Developer");
        builder.setMessage(email);
        builder.setPositiveButton("Copy Email", (dialog, which) -> {
            ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            ClipData clip = ClipData.newPlainText("Developer Email", email);
            clipboard.setPrimaryClip(clip);
            Toast.makeText(this, "Email copied", Toast.LENGTH_SHORT).show();
        });
        builder.setNeutralButton("Open Email", (dialog, which) -> {
            Intent intent = new Intent(Intent.ACTION_SENDTO);
            intent.setData(Uri.parse("mailto:" + email));
            if (intent.resolveActivity(getPackageManager()) != null) {
                startActivity(intent);
            } else {
                Toast.makeText(this, "No email app found", Toast.LENGTH_SHORT).show();
            }
        });
        builder.setNegativeButton("Cancel", null);
        builder.show();
    }
}
