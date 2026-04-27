package com.example.finalexer2badianajohnlyod;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class SplashScreenActivity extends AppCompatActivity {

    private static final int SPLASH_DURATION = 3000; // 3 seconds
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash_screen);

        mAuth = FirebaseAuth.getInstance();

        ImageView ivLogo    = findViewById(R.id.iv_logo);
        TextView tvAppName  = findViewById(R.id.tv_app_name);
        TextView tvSubtitle = findViewById(R.id.tv_subtitle);

        // Fade-in animation
        Animation fadeIn = AnimationUtils.loadAnimation(this, android.R.anim.fade_in);
        fadeIn.setDuration(1500);
        ivLogo.startAnimation(fadeIn);
        tvAppName.startAnimation(fadeIn);
        tvSubtitle.startAnimation(fadeIn);

        new Handler().postDelayed(() -> {
            FirebaseUser currentUser = mAuth.getCurrentUser();
            Intent intent;
            if (currentUser != null) {
                // Already logged in — go to main
                intent = new Intent(SplashScreenActivity.this, MainActivity.class);
            } else {
                // Not logged in — go to login
                intent = new Intent(SplashScreenActivity.this, LoginActivity.class);
            }
            startActivity(intent);
            finish();
        }, SPLASH_DURATION);
    }
}