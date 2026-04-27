package com.example.finalexer2badianajohnlyod;

import android.content.Intent;
import android.os.Bundle;
import android.text.InputFilter;
import android.text.Spanned;
import android.text.TextUtils;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    // UI
    private TextView  tvWelcome, tvStudentInfo;
    private EditText  etMidterm, etFinals;
    private Spinner   spinnerSemester;
    private Button    btnCompute, btnSave;
    private TextView  tvFinalGrade, tvEquivalent, tvDescriptive;
    private TextView  tvDescription, tvValidation;
    private View      cvResults; // CardView for results panel
    private ProgressBar progressBar;

    // Firebase
    private FirebaseAuth      mAuth;
    private DatabaseReference mUsersDb, mGradesDb;
    private FirebaseUser      currentUser;

    // Computed grade data (held for saving)
    private double computedFinalGrade     = -1;
    private double computedPointEquiv     = -1;
    private String computedDescriptive    = "";
    private String computedDescription    = "";
    private String computedValidation     = "";
    private String selectedSemester       = "";

    // Logged-in user profile
    private String userStudentId   = "";
    private String userFullName    = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Firebase
        mAuth       = FirebaseAuth.getInstance();
        currentUser = mAuth.getCurrentUser();
        mUsersDb    = FirebaseDatabase.getInstance().getReference("users");
        mGradesDb   = FirebaseDatabase.getInstance().getReference("grades");

        if (currentUser == null) {
            goToLogin();
            return;
        }

        // Bind views
        Toolbar toolbar   = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        tvWelcome       = findViewById(R.id.tv_welcome);
        tvStudentInfo   = findViewById(R.id.tv_student_info);
        spinnerSemester = findViewById(R.id.spinner_semester);
        etMidterm       = findViewById(R.id.et_midterm);
        etFinals        = findViewById(R.id.et_finals);
        btnCompute      = findViewById(R.id.btn_compute);
        btnSave         = findViewById(R.id.btn_save);
        tvFinalGrade    = findViewById(R.id.tv_final_grade);
        tvEquivalent    = findViewById(R.id.tv_equivalent);
        tvDescriptive   = findViewById(R.id.tv_descriptive);
        tvDescription   = findViewById(R.id.tv_description);
        tvValidation    = findViewById(R.id.tv_validation);
        progressBar     = findViewById(R.id.progress_bar);
        cvResults       = findViewById(R.id.cv_results);

        // Recommendation #5: Input Filter for 0-100
        InputFilter gradeFilter = new InputFilterMinMax(0.0, 100.0);
        etMidterm.setFilters(new InputFilter[]{gradeFilter});
        etFinals.setFilters(new InputFilter[]{gradeFilter});

        cvResults.setVisibility(View.GONE);
        btnSave.setVisibility(View.GONE);

        // Load user profile from Firebase
        loadUserProfile();

        btnCompute.setOnClickListener(v -> computeGrade());
        btnSave.setOnClickListener(v -> saveGradeToFirebase());
    }

    // Recommendation #5: Custom InputFilter
    private static class InputFilterMinMax implements InputFilter {
        private final double min, max;
        public InputFilterMinMax(double min, double max) {
            this.min = min;
            this.max = max;
        }
        @Override
        public CharSequence filter(CharSequence source, int start, int end, Spanned dest, int dstart, int dend) {
            try {
                String newVal = dest.toString().substring(0, dstart) + source.toString().substring(start, end) + dest.toString().substring(dend);
                double input = Double.parseDouble(newVal);
                if (isInRange(min, max, input)) return null;
            } catch (NumberFormatException ignored) {}
            return "";
        }
        private boolean isInRange(double a, double b, double c) {
            return b > a ? c >= a && c <= b : c >= b && c <= a;
        }
    }

    // ─────────────────────────────────────────────
    //  Load user profile from Realtime DB
    // ─────────────────────────────────────────────
    private void loadUserProfile() {
        String uid = currentUser.getUid();
        mUsersDb.child(uid).addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                User user = snapshot.getValue(User.class);
                if (user != null) {
                    userStudentId = user.getStudentId() != null ? user.getStudentId() : "";
                    userFullName  = user.getFullName()  != null ? user.getFullName()  : "";
                    tvWelcome.setText("Welcome, " + userFullName + "!");
                    tvStudentInfo.setText("Student ID: " + userStudentId
                            + "  |  " + user.getCourse() + " - " + user.getSection());
                } else {
                    tvWelcome.setText("Welcome!");
                }
            }
            @Override
            public void onCancelled(DatabaseError error) {
                tvWelcome.setText("Welcome!");
            }
        });
    }

    // ─────────────────────────────────────────────
    //  Grade Computation
    // ─────────────────────────────────────────────
    private void computeGrade() {
        String m = etMidterm.getText().toString().trim();
        String f = etFinals.getText().toString().trim();
        selectedSemester = spinnerSemester.getSelectedItem().toString();

        if (TextUtils.isEmpty(m)) {
            etMidterm.setError("Midterm grade is required");
            etMidterm.requestFocus(); return;
        }
        if (TextUtils.isEmpty(f)) {
            etFinals.setError("Finals grade is required");
            etFinals.requestFocus(); return;
        }

        double midterm, finals;
        try {
            midterm = Double.parseDouble(m);
            finals  = Double.parseDouble(f);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Please enter valid numeric grades", Toast.LENGTH_SHORT).show();
            return;
        }

        // Updated Formula: 50% Midterm + 50% Finals
        double finalGrade = (midterm * 0.50) + (finals * 0.50);
        finalGrade = Math.round(finalGrade * 100.0) / 100.0;

        // Evaluate grade
        double[] gradeResult = getPointEquivalent(finalGrade);
        double pointEquiv = gradeResult[0];

        String descriptive  = getDescriptiveGrade(finalGrade);
        String description  = buildDescription(finalGrade, pointEquiv, descriptive);
        String validation   = buildValidation(finalGrade, pointEquiv);

        // Store for saving
        computedFinalGrade  = finalGrade;
        computedPointEquiv  = pointEquiv;
        computedDescriptive = descriptive;
        computedDescription = description;
        computedValidation  = validation;

        // Display results
        cvResults.setVisibility(View.VISIBLE);
        tvFinalGrade.setText(String.format(Locale.US, "Final Grade: %.2f (%s)", finalGrade, selectedSemester));
        tvEquivalent.setText(String.format(Locale.US, "Point Equivalent: %.2f", pointEquiv));
        tvDescriptive.setText("Descriptive: " + descriptive);
        tvDescription.setText(description);
        tvValidation.setText(validation);

        btnSave.setVisibility(View.VISIBLE);
    }

    private double[] getPointEquivalent(double grade) {
        if (grade >= 97 && grade <= 100) return new double[]{1.00};
        if (grade >= 94)                 return new double[]{1.25};
        if (grade >= 91)                 return new double[]{1.50};
        if (grade >= 88)                 return new double[]{1.75};
        if (grade >= 85)                 return new double[]{2.00};
        if (grade >= 82)                 return new double[]{2.25};
        if (grade >= 79)                 return new double[]{2.50};
        if (grade >= 76)                 return new double[]{2.75};
        if (grade >= 75)                 return new double[]{3.00};
        return new double[]{5.00};
    }

    private String getDescriptiveGrade(double grade) {
        if (grade >= 97) return "Highly Excellent";
        if (grade >= 94) return "Excellent";
        if (grade >= 91) return "Very Superior";
        if (grade >= 88) return "Superior";
        if (grade >= 85) return "Very Good";
        if (grade >= 82) return "Good";
        if (grade >= 79) return "Satisfactory";
        if (grade >= 76) return "Fair";
        if (grade >= 75) return "Passed";
        return "Failed";
    }

    private String buildDescription(double finalGrade, double pointEquiv, String descriptive) {
        if (finalGrade < 75) {
            return String.format(Locale.US,
                    "The student received a final grade of %.2f in %s, which corresponds to a point " +
                            "equivalent of %.2f (%s). This indicates that the student did not meet the " +
                            "minimum passing requirement of 75.",
                    finalGrade, selectedSemester, pointEquiv, descriptive);
        }
        return String.format(Locale.US,
                "The student received a final grade of %.2f in %s, which corresponds to a point " +
                        "equivalent of %.2f (%s). This reflects the performance for the semester. " +
                        "The grade indicates a %s level of academic performance.",
                finalGrade, selectedSemester, pointEquiv, descriptive, descriptive.toLowerCase());
    }

    private String buildValidation(double finalGrade, double pointEquiv) {
        StringBuilder sb = new StringBuilder();
        if (finalGrade >= 0 && finalGrade <= 100) {
            sb.append("✔ Final grade (").append(String.format(Locale.US, "%.2f", finalGrade))
                    .append(") is within the valid range of 0–100.\n");
        } else {
            sb.append("✘ Final grade is out of the acceptable range (0–100).\n");
        }
        if (pointEquiv == 1.00 || pointEquiv == 1.25 || pointEquiv == 1.50 ||
                pointEquiv == 1.75 || pointEquiv == 2.00 || pointEquiv == 2.25 ||
                pointEquiv == 2.50 || pointEquiv == 2.75 || pointEquiv == 3.00 ||
                pointEquiv == 5.00) {
            sb.append("✔ Point equivalent (").append(String.format(Locale.US, "%.2f", pointEquiv))
                    .append(") is a valid grading system value.\n");
        } else {
            sb.append("✘ Point equivalent is not a recognized value.\n");
        }
        if (finalGrade >= 75) {
            sb.append("✔ Student has PASSED the subject.");
        } else {
            sb.append("✘ Student has FAILED the subject. Grade does not meet the passing mark of 75.");
        }
        return sb.toString();
    }

    private void saveGradeToFirebase() {
        if (computedFinalGrade < 0) {
            Toast.makeText(this, "Please compute a grade first", Toast.LENGTH_SHORT).show();
            return;
        }

        progressBar.setVisibility(View.VISIBLE);
        btnSave.setEnabled(false);

        String timestamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(new Date());
        double midterm = Double.parseDouble(etMidterm.getText().toString().trim());
        double finals  = Double.parseDouble(etFinals.getText().toString().trim());

        GradeRecord record = new GradeRecord(
                userStudentId, userFullName, selectedSemester, 0,
                midterm, finals, computedFinalGrade, computedPointEquiv,
                computedDescriptive, computedDescription, computedValidation, timestamp
        );

        String uid    = currentUser.getUid();
        String pushId = mGradesDb.child(uid).push().getKey();

        mGradesDb.child(uid).child(pushId).setValue(record)
                .addOnCompleteListener(task -> {
                    progressBar.setVisibility(View.GONE);
                    btnSave.setEnabled(true);
                    if (task.isSuccessful()) {
                        Toast.makeText(this, "Grade saved to database!", Toast.LENGTH_SHORT).show();
                        btnSave.setVisibility(View.GONE);
                        showSaveSuccessDialog();
                    } else {
                        Toast.makeText(this, "Save failed: " + task.getException().getMessage(), Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void showSaveSuccessDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Grade Saved")
                .setMessage(String.format(Locale.US,
                        "Student: %s\nStudent ID: %s\nSemester: %s\n\nFinal Grade: %.2f\nPoint Equivalent: %.2f\nDescriptive: %s\n\nSuccessfully saved to Firebase Realtime Database.",
                        userFullName, userStudentId, selectedSemester,
                        computedFinalGrade, computedPointEquiv, computedDescriptive))
                .setPositiveButton("OK", null)
                .show();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_history) {
            startActivity(new Intent(this, HistoryActivity.class));
            return true;
        } else if (id == R.id.action_profile) {
            startActivity(new Intent(this, ProfileActivity.class));
            return true;
        } else if (id == R.id.action_logout) {
            confirmLogout();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void confirmLogout() {
        new AlertDialog.Builder(this)
                .setTitle("Logout")
                .setMessage("Are you sure you want to logout?")
                .setPositiveButton("Yes", (d, w) -> {
                    mAuth.signOut();
                    goToLogin();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void goToLogin() {
        startActivity(new Intent(this, LoginActivity.class));
        finish();
    }
}