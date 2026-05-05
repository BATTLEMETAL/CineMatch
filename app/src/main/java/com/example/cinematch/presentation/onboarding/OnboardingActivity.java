package com.example.cinematch.presentation.onboarding;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

import com.example.cinematch.R;
import com.example.cinematch.presentation.main.MainActivity;

public class OnboardingActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        SharedPreferences prefs = getSharedPreferences("onboarding", MODE_PRIVATE);
        boolean shown = prefs.getBoolean("shown", false);

        if (shown) {
            startActivity(new Intent(this, MainActivity.class));
            finish();
            return;
        }

        setContentView(R.layout.activity_onboarding);

        Button btnStart = findViewById(R.id.btnStart);
        btnStart.setOnClickListener(v -> {
            prefs.edit().putBoolean("shown", true).apply();
            startActivity(new Intent(this, MainActivity.class));
            finish();
        });
    }
}
