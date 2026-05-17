package com.example.geminitest;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.text.method.HideReturnsTransformationMethod;
import android.text.method.PasswordTransformationMethod;
import android.util.Patterns;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class SignUpActivity extends AppCompatActivity {

    private EditText etUsername, etEmail, etPassword, etConfirmPassword;
    private ImageView ivShowPassword, ivShowConfirmPassword, ivEmailCheck;
    private CheckBox cbRememberMe;
    private boolean isPasswordVisible = false;
    private boolean isConfirmPasswordVisible = false;

    private FirebaseAuth mAuth;
    private FirebaseRepository firebaseRepository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sign_up);

        mAuth = FirebaseAuth.getInstance();
        firebaseRepository = new FirebaseRepository(this);

        etUsername = findViewById(R.id.etUsername);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);
        ivShowPassword = findViewById(R.id.ivShowPassword);
        ivShowConfirmPassword = findViewById(R.id.ivShowConfirmPassword);
        ivEmailCheck = findViewById(R.id.emailValidIcon);
        cbRememberMe = findViewById(R.id.cbRememberMe);
        Button btnSignUp = findViewById(R.id.btnSignUp);

        View btnBack = findViewById(R.id.btnBack);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        View btnInfo = findViewById(R.id.btnInfo);
        if (btnInfo != null) {
            btnInfo.setOnClickListener(v -> startActivity(new Intent(SignUpActivity.this, DeveloperInfoActivity.class)));
        }

        if (etEmail != null && ivEmailCheck != null) {
            etEmail.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                    String email = s.toString().trim();
                    if (!email.isEmpty() && Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                        if (ivEmailCheck.getVisibility() == View.GONE) {
                            ivEmailCheck.setVisibility(View.VISIBLE);
                            Animation animation = AnimationUtils.loadAnimation(SignUpActivity.this, R.anim.anim_fade_in_scale);
                            ivEmailCheck.startAnimation(animation);
                        }
                        etEmail.setError(null);
                    } else {
                        ivEmailCheck.setVisibility(View.GONE);
                        if (!email.isEmpty()) {
                            etEmail.setError("Add a valid email");
                        }
                    }
                }

                @Override
                public void afterTextChanged(Editable s) {}
            });
        }

        if (ivShowPassword != null && etPassword != null) {
            ivShowPassword.setOnClickListener(v -> {
                isPasswordVisible = !isPasswordVisible;
                togglePasswordVisibility(etPassword, isPasswordVisible);
            });
        }

        if (ivShowConfirmPassword != null && etConfirmPassword != null) {
            ivShowConfirmPassword.setOnClickListener(v -> {
                isConfirmPasswordVisible = !isConfirmPasswordVisible;
                togglePasswordVisibility(etConfirmPassword, isConfirmPasswordVisible);
            });
        }

        if (btnSignUp != null) {
            btnSignUp.setOnClickListener(v -> handleSignUp());
        }
    }

    private void togglePasswordVisibility(EditText editText, boolean isVisible) {
        if (editText == null) return;
        int cursorPosition = editText.getSelectionStart();
        if (isVisible) {
            editText.setTransformationMethod(HideReturnsTransformationMethod.getInstance());
        } else {
            editText.setTransformationMethod(PasswordTransformationMethod.getInstance());
        }
        editText.setSelection(cursorPosition);
    }

    private void handleSignUp() {
        if (etUsername == null || etEmail == null || etPassword == null || etConfirmPassword == null) return;

        String username = etUsername.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        String confirmPassword = etConfirmPassword.getText().toString().trim();

        if (username.isEmpty()) {
            etUsername.setError("Username cannot be empty");
            return;
        }
        if (email.isEmpty()) {
            etEmail.setError("Email cannot be empty");
            return;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError("Add a valid email");
            return;
        }
        if (password.isEmpty()) {
            etPassword.setError("Password cannot be empty");
            return;
        }
        if (confirmPassword.isEmpty()) {
            etConfirmPassword.setError("Confirm Password cannot be empty");
            return;
        }
        if (!password.equals(confirmPassword)) {
            etConfirmPassword.setError("Passwords do not match");
            return;
        }

        View loadingIndicator = findViewById(R.id.loadingIndicator);
        if (loadingIndicator != null) {
            loadingIndicator.setVisibility(View.VISIBLE);
        }

        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        FirebaseUser user = mAuth.getCurrentUser();
                        if (user != null) {
                            firebaseRepository.saveSignupData(username, email, cbRememberMe != null && cbRememberMe.isChecked());
                            completeRegistration();
                        }
                    } else {
                        if (loadingIndicator != null) {
                            loadingIndicator.setVisibility(View.GONE);
                        }
                        String error = task.getException() != null ? task.getException().getMessage() : "Registration failed";
                        Toast.makeText(SignUpActivity.this, "Registration failed: " + error, Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void completeRegistration() {
        View loadingIndicator = findViewById(R.id.loadingIndicator);
        if (loadingIndicator != null) {
            loadingIndicator.setVisibility(View.GONE);
        }

        Toast.makeText(this, "Registration successful", Toast.LENGTH_SHORT).show();

        Intent intent = new Intent(SignUpActivity.this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        startActivity(intent);
        finish();
    }
}
