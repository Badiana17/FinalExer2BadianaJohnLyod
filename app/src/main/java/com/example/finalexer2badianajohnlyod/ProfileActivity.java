package com.example.finalexer2badianajohnlyod;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.*;

public class ProfileActivity extends AppCompatActivity {

    private EditText etName, etStudentId, etCourse, etSection;
    private Button btnUpdate;
    private ProgressBar progressBar;
    private DatabaseReference mUserDb;
    private String uid;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        Toolbar toolbar = findViewById(R.id.toolbar_profile);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        etName = findViewById(R.id.et_profile_name);
        etStudentId = findViewById(R.id.et_profile_student_id);
        etCourse = findViewById(R.id.et_profile_course);
        etSection = findViewById(R.id.et_profile_section);
        btnUpdate = findViewById(R.id.btn_update_profile);
        progressBar = findViewById(R.id.profile_progress_bar);

        uid = FirebaseAuth.getInstance().getUid();
        mUserDb = FirebaseDatabase.getInstance().getReference("users").child(uid);

        loadUserData();

        btnUpdate.setOnClickListener(v -> updateProfile());
    }

    private void loadUserData() {
        progressBar.setVisibility(View.VISIBLE);
        mUserDb.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                progressBar.setVisibility(View.GONE);
                User user = snapshot.getValue(User.class);
                if (user != null) {
                    etName.setText(user.getFullName());
                    etStudentId.setText(user.getStudentId());
                    etCourse.setText(user.getCourse());
                    etSection.setText(user.getSection());
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                progressBar.setVisibility(View.GONE);
            }
        });
    }

    private void updateProfile() {
        String name = etName.getText().toString().trim();
        String studentId = etStudentId.getText().toString().trim();
        String course = etCourse.getText().toString().trim();
        String section = etSection.getText().toString().trim();

        if (TextUtils.isEmpty(name) || TextUtils.isEmpty(studentId) || TextUtils.isEmpty(course) || TextUtils.isEmpty(section)) {
            Toast.makeText(this, "All fields are required", Toast.LENGTH_SHORT).show();
            return;
        }

        progressBar.setVisibility(View.VISIBLE);
        btnUpdate.setEnabled(false);

        mUserDb.child("fullName").setValue(name);
        mUserDb.child("studentId").setValue(studentId);
        mUserDb.child("course").setValue(course);
        mUserDb.child("section").setValue(section).addOnCompleteListener(task -> {
            progressBar.setVisibility(View.GONE);
            btnUpdate.setEnabled(true);
            if (task.isSuccessful()) {
                Toast.makeText(ProfileActivity.this, "Profile updated successfully!", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(ProfileActivity.this, "Update failed: " + task.getException().getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}