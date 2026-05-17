package com.example.geminitest;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.method.HideReturnsTransformationMethod;
import android.text.method.PasswordTransformationMethod;
import android.view.MotionEvent;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

public class MainActivity extends AppCompatActivity {

    private EditText etEmail, etPassword;
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    @SuppressLint("ClickableViewAccessibility")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        etEmail = findViewById(R.id.etUsername);
        if (etEmail != null) {
            etEmail.setHint("Enter Email");
        }
        
        etPassword = findViewById(R.id.etPassword);
        ImageView ivShowPassword = findViewById(R.id.ivShowPassword);
        View btnSignIn = findViewById(R.id.btnSignIn);
        View btnRegister = findViewById(R.id.btnRegister);

        SharedPreferences sharedPreferences = getSharedPreferences("ScholarSyncPrefs", MODE_PRIVATE);
        boolean rememberMe = sharedPreferences.getBoolean("rememberMe", false);
        if (rememberMe) {
            etEmail.setText(sharedPreferences.getString("registeredEmail", ""));
        }

        View loadingIndicator = findViewById(R.id.loadingIndicator);

        if (ivShowPassword != null && etPassword != null) {
            ivShowPassword.setOnTouchListener((v, event) -> {
                int cursorPosition = etPassword.getSelectionStart();
                switch (event.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        etPassword.setTransformationMethod(HideReturnsTransformationMethod.getInstance());
                        etPassword.setSelection(cursorPosition);
                        return true;
                    case MotionEvent.ACTION_UP:
                    case MotionEvent.ACTION_CANCEL:
                        etPassword.setTransformationMethod(PasswordTransformationMethod.getInstance());
                        etPassword.setSelection(cursorPosition);
                        return true;
                }
                return false;
            });
        }

        if (btnSignIn != null) {
            btnSignIn.setOnClickListener(v -> {
                String email = etEmail != null ? etEmail.getText().toString().trim() : "";
                String password = etPassword != null ? etPassword.getText().toString().trim() : "";

                if (email.isEmpty() || password.isEmpty()) {
                    Toast.makeText(this, "Please enter email and password", Toast.LENGTH_SHORT).show();
                    return;
                }

                if (loadingIndicator != null) {
                    loadingIndicator.setVisibility(View.VISIBLE);
                }

                mAuth.signInWithEmailAndPassword(email, password)
                        .addOnCompleteListener(this, task -> {
                            if (task.isSuccessful()) {
                                FirebaseUser user = mAuth.getCurrentUser();
                                if (user != null) {
                                    fetchUserDataAndProceed(user.getUid(), email);
                                }
                            } else {
                                if (loadingIndicator != null) {
                                    loadingIndicator.setVisibility(View.GONE);
                                }
                                Toast.makeText(MainActivity.this, "Invalid email or password", Toast.LENGTH_SHORT).show();
                            }
                        });
            });
        }

        if (btnRegister != null) {
            btnRegister.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, SignUpActivity.class)));
        }

        View btnBack = findViewById(R.id.btnBack);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        setupSocialLoginDemo();
    }

    private void fetchUserDataAndProceed(String uid, String email) {
        db.collection("users").document(uid).collection("profile").document("main").get()
                .addOnSuccessListener(documentSnapshot -> {
                    String username = documentSnapshot.getString("username");
                    if (username == null) username = "User";
                    saveSessionAndNavigate(username, email, uid);
                })
                .addOnFailureListener(e -> {
                    // Fallback to users/{uid}
                    db.collection("users").document(uid).get()
                            .addOnSuccessListener(doc -> {
                                String username = doc.getString("username");
                                if (username == null) username = "User";
                                saveSessionAndNavigate(username, email, uid);
                            })
                            .addOnFailureListener(err -> saveSessionAndNavigate("User", email, uid));
                });
    }

    private void saveSessionAndNavigate(String username, String email, String uid) {
        View loadingIndicator = findViewById(R.id.loadingIndicator);
        if (loadingIndicator != null) {
            loadingIndicator.setVisibility(View.GONE);
        }

        SharedPreferences sharedPreferences = getSharedPreferences("ScholarSyncPrefs", MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putString("firebaseUid", uid);
        editor.putString("registeredUsername", username);
        editor.putString("registeredEmail", email);
        editor.putBoolean("isSignedIn", true);
        editor.putBoolean("isRegistered", true);
        editor.putString("lastScreen", "MyTasks");
        editor.apply();

        startActivity(new Intent(MainActivity.this, UserInfoActivity.class));
        finish();
    }

    private void setupSocialLoginDemo() {
        View ivFacebook = findViewById(R.id.ivFacebook);
        View ivGoogle = findViewById(R.id.ivGoogle);
        View ivApple = findViewById(R.id.ivApple);

        if (ivFacebook != null) {
            ivFacebook.setOnClickListener(v -> performSocialLogin("Facebook", "Facebook User", "facebookuser@scholarsync.com"));
        }
        if (ivGoogle != null) {
            ivGoogle.setOnClickListener(v -> performSocialLogin("Google", "Google User", "googleuser@scholarsync.com"));
        }
        if (ivApple != null) {
            ivApple.setOnClickListener(v -> performSocialLogin("Apple", "Apple User", "appleuser@icloud.com"));
        }
    }

    private void performSocialLogin(String provider, String username, String email) {
        saveSessionAndNavigate(username, email, "demo_uid");
        Toast.makeText(this, "Signed in with " + provider, Toast.LENGTH_SHORT).show();
    }
}
