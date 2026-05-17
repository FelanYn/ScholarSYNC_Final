package com.example.geminitest;

import android.Manifest;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

public class UserInfoActivity extends AppCompatActivity {

    private static final int PICK_IMAGE = 1;
    private static final int TAKE_PHOTO = 2;
    private static final int PERMISSION_CODE = 100;

    private ImageView ivUserPhoto;
    private EditText etUsername, etEmail;
    private TextView tvUserName;

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    private FirebaseRepository firebaseRepository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_info);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
        firebaseRepository = new FirebaseRepository(this);

        ivUserPhoto = findViewById(R.id.ivUserPhoto);
        etUsername = findViewById(R.id.etUsername);
        etEmail = findViewById(R.id.etEmail);
        tvUserName = findViewById(R.id.tvUserName);

        loadUserData();

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        findViewById(R.id.btnInfo).setOnClickListener(v -> startActivity(new Intent(this, DeveloperInfoActivity.class)));
        findViewById(R.id.btnLogout).setOnClickListener(v -> showLogoutDialog());
        findViewById(R.id.btnEditProfile).setOnClickListener(v -> showImagePickerDialog());
        
        View navGrid = findViewById(R.id.navGrid);
        if (navGrid != null) {
            navGrid.setOnClickListener(v -> startActivity(new Intent(this, AllTasksActivity.class)));
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        SharedPreferences prefs = getSharedPreferences("ScholarSyncPrefs", MODE_PRIVATE);
        if (prefs.getBoolean("isSignedIn", false)) {
            prefs.edit().putString("lastScreen", "Profile").apply();
        }
    }

    private void loadUserData() {
        SharedPreferences prefs = getSharedPreferences("ScholarSyncPrefs", MODE_PRIVATE);
        String username = prefs.getString("registeredUsername", "Guest User");
        String email = prefs.getString("registeredEmail", "No email saved");
        String imageUriStr = prefs.getString("profileImageUri", null);

        if (username.isEmpty()) username = "Guest User";
        if (email.isEmpty()) email = "No email saved";

        etUsername.setText(username);
        etEmail.setText(email);
        tvUserName.setText(username);

        if (imageUriStr != null && !imageUriStr.isEmpty()) {
            try {
                Uri imageUri = Uri.parse(imageUriStr);
                ivUserPhoto.setImageURI(imageUri);
            } catch (Exception e) {
                ivUserPhoto.setImageResource(R.drawable.me_1);
            }
        } else {
            ivUserPhoto.setImageResource(R.drawable.me_1);
        }

        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser != null) {
            db.collection("users").document(currentUser.getUid()).collection("profile").document("main").get()
                    .addOnSuccessListener(documentSnapshot -> {
                        String fsUsername = documentSnapshot.getString("username");
                        String fsEmail = documentSnapshot.getString("email");
                        String fsImage = documentSnapshot.getString("profileImageUri");
                        
                        if (fsUsername != null && !fsUsername.isEmpty()) {
                            etUsername.setText(fsUsername);
                            tvUserName.setText(fsUsername);
                            prefs.edit().putString("registeredUsername", fsUsername).apply();
                        }
                        if (fsEmail != null && !fsEmail.isEmpty()) {
                            etEmail.setText(fsEmail);
                            prefs.edit().putString("registeredEmail", fsEmail).apply();
                        }
                        if (fsImage != null && !fsImage.isEmpty() && (imageUriStr == null || !imageUriStr.equals(fsImage))) {
                            ivUserPhoto.setImageURI(Uri.parse(fsImage));
                            prefs.edit().putString("profileImageUri", fsImage).apply();
                        }
                    });
        }
    }

    private void showImagePickerDialog() {
        String[] options = {"Choose from Gallery", "Take Photo", "Cancel"};
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Edit Profile Picture");
        builder.setItems(options, (dialog, which) -> {
            if (which == 0) {
                checkPermissionAndOpenGallery();
            } else if (which == 1) {
                checkPermissionAndOpenCamera();
            }
        });
        builder.show();
    }

    private void checkPermissionAndOpenGallery() {
        String permission = (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) ? 
                Manifest.permission.READ_MEDIA_IMAGES : Manifest.permission.READ_EXTERNAL_STORAGE;
        
        if (ContextCompat.checkSelfPermission(this, permission) == PackageManager.PERMISSION_GRANTED) {
            openGallery();
        } else {
            ActivityCompat.requestPermissions(this, new String[]{permission}, PERMISSION_CODE);
        }
    }

    private void checkPermissionAndOpenCamera() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
            openCamera();
        } else {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.CAMERA}, PERMISSION_CODE);
        }
    }

    private void openGallery() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        startActivityForResult(intent, PICK_IMAGE);
    }

    private void openCamera() {
        Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        if (intent.resolveActivity(getPackageManager()) != null) {
            startActivityForResult(intent, TAKE_PHOTO);
        } else {
            Toast.makeText(this, "Camera not available", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            Toast.makeText(this, "Permission granted", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Permission denied", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == RESULT_OK && data != null) {
            if (requestCode == PICK_IMAGE) {
                Uri selectedImage = data.getData();
                if (selectedImage != null) {
                    ivUserPhoto.setImageURI(selectedImage);
                    firebaseRepository.saveProfileData(etUsername.getText().toString(), etEmail.getText().toString(), selectedImage.toString());
                }
            } else if (requestCode == TAKE_PHOTO) {
                Bundle extras = data.getExtras();
                if (extras != null) {
                    Bitmap imageBitmap = (Bitmap) extras.get("data");
                    if (imageBitmap != null) {
                        ivUserPhoto.setImageBitmap(imageBitmap);
                        // Bitmaps cannot be easily stored in Firestore as URI, usually stored in Cloud Storage.
                        // For now we just update locally and skip sync for simple bitmap.
                    }
                }
            }
        }
    }

    private void showLogoutDialog() {
        startActivity(new Intent(this, LogoutDialogActivity.class));
    }
}
