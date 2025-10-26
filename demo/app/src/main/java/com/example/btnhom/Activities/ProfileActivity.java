package com.example.btnhom.Activities;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.btnhom.Model.UserModel;
import com.example.btnhom.R;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.squareup.picasso.Picasso;

import java.util.Objects;

public class ProfileActivity extends AppCompatActivity {

    private TextView tvFullName, tvPhone, tvEmail, tvPassword, tvBirthdate;
    private ImageView profileImage;
    private Button btnLogout, btnEditImage;
    private BottomNavigationView bottomNavigationBar;

    private FirebaseAuth mAuth;
    private DatabaseReference mDatabase;
    private StorageReference storageReference;

    private static final int PICK_IMAGE_REQUEST = 1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        // Ánh xạ view
        tvFullName = findViewById(R.id.tv_full_name);
        tvPhone = findViewById(R.id.tv_phone);
        tvEmail = findViewById(R.id.tv_email);
        tvPassword = findViewById(R.id.tv_password);
        tvBirthdate = findViewById(R.id.tv_birthdate);
        profileImage = findViewById(R.id.profile_image);
        btnLogout = findViewById(R.id.btn_logout);
        btnEditImage = findViewById(R.id.btn_edit_image);
        bottomNavigationBar = findViewById(R.id.nav_view);

        // Firebase setup
        mAuth = FirebaseAuth.getInstance();
        mDatabase = FirebaseDatabase.getInstance().getReference("Users");
        storageReference = FirebaseStorage.getInstance().getReference("profile_images");

        loadUserData();
        setupBottomNavigation();

        btnLogout.setOnClickListener(v -> {
            mAuth.signOut();
            Intent intent = new Intent(ProfileActivity.this, IntroActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK); // Xóa stack
            startActivity(intent);
            finish();
        });


        btnEditImage.setOnClickListener(v -> openFileChooser());
    }

    private void setupBottomNavigation() {
        bottomNavigationBar.setSelectedItemId(R.id.profile);

        bottomNavigationBar.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();

            if (itemId == R.id.profile) {
                return true;
            } else if (itemId == R.id.home) {
                startActivity(new Intent(this, MainActivity.class));
            } else if (itemId == R.id.bookmark) {
                startActivity(new Intent(this, BmarkActivity.class));
            } else if (itemId == R.id.explorer) {
                startActivity(new Intent(this, ExplorerActivity.class));
            }

            overridePendingTransition(0, 0);
            return true;
        });
    }

    private void loadUserData() {
        String userId = Objects.requireNonNull(mAuth.getCurrentUser()).getUid();
        mDatabase.child(userId).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                if (dataSnapshot.exists()) {
                    UserModel user = dataSnapshot.getValue(UserModel.class);
                    if (user != null) {
                        tvFullName.setText(user.getName());
                        tvPhone.setText(user.getPhone());
                        tvEmail.setText(user.getEmail());
                        tvPassword.setText("********");
                        tvBirthdate.setText(user.getBirthdate());

                        if (user.getProfileImageUrl() != null && !user.getProfileImageUrl().isEmpty()) {
                            Picasso.get().load(user.getProfileImageUrl()).into(profileImage);
                        } else {
                            profileImage.setImageResource(R.drawable.ic_user);
                        }
                    }
                }
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
                Toast.makeText(ProfileActivity.this, "Lỗi khi tải dữ liệu: " + databaseError.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void openFileChooser() {
        Intent intent = new Intent();
        intent.setType("image/*");
        intent.setAction(Intent.ACTION_GET_CONTENT);
        startActivityForResult(intent, PICK_IMAGE_REQUEST);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK && data != null && data.getData() != null) {
            Uri imageUri = data.getData();
            uploadImageToFirebase(imageUri);
        }
    }

    private void uploadImageToFirebase(Uri imageUri) {
        String userId = mAuth.getCurrentUser().getUid();
        StorageReference fileRef = storageReference.child(userId + ".jpg");

        fileRef.putFile(imageUri)
                .addOnSuccessListener(taskSnapshot -> fileRef.getDownloadUrl().addOnSuccessListener(uri -> {
                    String imageUrl = uri.toString();

                    // Lưu URL vào Firebase Realtime Database
                    mDatabase.child(userId).child("profileImageUrl").setValue(imageUrl)
                            .addOnSuccessListener(aVoid -> {
                                Picasso.get().load(imageUrl).into(profileImage);
                                Toast.makeText(ProfileActivity.this, "Cập nhật ảnh thành công", Toast.LENGTH_SHORT).show();
                            });
                }))
                .addOnFailureListener(e -> {
                    Toast.makeText(ProfileActivity.this, "Lỗi khi tải ảnh: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }
}
