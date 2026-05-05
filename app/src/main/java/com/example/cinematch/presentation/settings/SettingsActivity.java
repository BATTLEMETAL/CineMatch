package com.example.cinematch.presentation.settings;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Switch;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

import com.example.cinematch.R;

public class SettingsActivity extends AppCompatActivity {

    private Switch switchDarkMode;
    private Button btnClearHistory;
    private SharedPreferences settingsPrefs, historyPrefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        switchDarkMode = findViewById(R.id.switchDarkMode);
        btnClearHistory = findViewById(R.id.btnClearHistory);

        settingsPrefs = getSharedPreferences("settings", MODE_PRIVATE);
        historyPrefs = getSharedPreferences("history", MODE_PRIVATE);

        boolean isDark = settingsPrefs.getBoolean("dark_mode", false);
        switchDarkMode.setChecked(isDark);

        switchDarkMode.setOnCheckedChangeListener((v, checked) -> {
            settingsPrefs.edit().putBoolean("dark_mode", checked).apply();
            AppCompatDelegate.setDefaultNightMode(
                    checked ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO
            );
        });

        btnClearHistory.setOnClickListener(v -> {
            historyPrefs.edit().clear().apply();
            Toast.makeText(this, "Historia wyszukiwań wyczyszczona", Toast.LENGTH_SHORT).show();
        });
    }
}
