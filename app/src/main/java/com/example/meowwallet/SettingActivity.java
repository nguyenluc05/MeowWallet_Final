package com.example.meowwallet;

import android.app.AlarmManager;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.TimePickerDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import java.util.Calendar;

public class SettingActivity extends AppCompatActivity {

    TextView tvName, tvEmail, tvReminderTime;
    RelativeLayout btnLogout, btnDeleteAcc, btnProfile, btnChangePass;
    // Thêm 3 nút mới
    RelativeLayout btnResetData, btnAboutUs, btnContact;
    Switch switchBudget, switchReminder;
    ImageView btnBack;
    DatabaseHelper db;
    String userEmail;
    SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_setting);

        createNotificationChannel();

        db = new DatabaseHelper(this);
        prefs = getSharedPreferences("UserSession", MODE_PRIVATE);
        userEmail = prefs.getString("email", "");

        // Ánh xạ
        tvName = findViewById(R.id.tvUserName);
        tvEmail = findViewById(R.id.tvUserEmail);
        tvReminderTime = findViewById(R.id.tvReminderTime);

        btnLogout = findViewById(R.id.btnLogout);
        btnDeleteAcc = findViewById(R.id.btnDeleteAccount);
        btnProfile = findViewById(R.id.btnProfile);
        btnChangePass = findViewById(R.id.btnChangePass);
        btnBack = findViewById(R.id.btnBack);

        // 3 NÚT MỚI
        btnResetData = findViewById(R.id.btnResetData);
        btnAboutUs = findViewById(R.id.btnAboutUs);
        btnContact = findViewById(R.id.btnContact);

        switchBudget = findViewById(R.id.switchBudgetAlert);
        switchReminder = findViewById(R.id.switchReminder);

        // Hiển thị Info
        tvEmail.setText(userEmail);
        tvName.setText(db.getUserName(userEmail));

        // --- 1. XỬ LÝ RESET DATA ---
        btnResetData.setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setTitle("Clear All Data")
                    .setMessage("Are you sure? This will delete all expenses and budgets, but keep your account.")
                    .setPositiveButton("CLEAR", (dialog, which) -> {
                        boolean success = db.resetUserData(userEmail);
                        if (success) {
                            Toast.makeText(this, "All data cleared!", Toast.LENGTH_SHORT).show();
                        } else {
                            Toast.makeText(this, "Data is already empty", Toast.LENGTH_SHORT).show();
                        }
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        });

        btnAboutUs.setOnClickListener(v -> {
            String aboutText = "MeowWallet v1.0\n\n" +
                    "Your ultimate personal finance companion designed to help students manage expenses, set smart budgets, and achieve financial goals.\n\n" +
                    "Key Features:\n" +
                    "• Expense & Income Tracking\n" +
                    "• Visual Financial Reports\n" +
                    "• Smart Budget Alerts\n\n" +
                    "Developed by:\n" +
                    "Nguyen Van Luc (BS00843)\n" +
                    "Thach Thien (BS00371)\n\n" +
                    "Course: Unit 22 - Application Development\n" +
                    "Class: SE07203\n\n" +
                    "© 2025 MeowWallet Team. All rights reserved.";

            new AlertDialog.Builder(this)
                    .setTitle("About MeowWallet")
                    .setMessage(aboutText)
                    .setPositiveButton("Close", null)
                    .show();
        });

        // --- 3. XỬ LÝ CONTACT SUPPORT ---
        btnContact.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_SENDTO);
            intent.setData(Uri.parse("mailto:"));
            intent.putExtra(Intent.EXTRA_EMAIL, new String[]{"support@meowwallet.com"}); // Email giả định
            intent.putExtra(Intent.EXTRA_SUBJECT, "Feedback for MeowWallet");

            try {
                startActivity(Intent.createChooser(intent, "Send Email using..."));
            } catch (Exception e) {
                Toast.makeText(this, "No Email App found", Toast.LENGTH_SHORT).show();
            }
        });

        // --- CÁC CHỨC NĂNG CŨ ---
        btnProfile.setOnClickListener(v -> startActivity(new Intent(this, ProfileActivity.class)));
        btnChangePass.setOnClickListener(v -> startActivity(new Intent(this, ChangePasswordActivity.class)));
        btnBack.setOnClickListener(v -> finish());

        // Budget Alert
        boolean isBudgetAlert = prefs.getBoolean("isBudgetAlert", true);
        switchBudget.setChecked(isBudgetAlert);
        switchBudget.setOnCheckedChangeListener((buttonView, isChecked) -> {
            prefs.edit().putBoolean("isBudgetAlert", isChecked).apply();
            Toast.makeText(this, isChecked ? "Alerts Enabled" : "Alerts Disabled", Toast.LENGTH_SHORT).show();
        });

        // Daily Reminder
        boolean isReminder = prefs.getBoolean("isReminder", false);
        switchReminder.setChecked(isReminder);
        String savedTime = prefs.getString("reminderTime", "20:00");
        tvReminderTime.setText(savedTime);

        switchReminder.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                Calendar cal = Calendar.getInstance();
                int hour = Integer.parseInt(savedTime.split(":")[0]);
                int min = Integer.parseInt(savedTime.split(":")[1]);

                TimePickerDialog timePickerDialog = new TimePickerDialog(this, (view, hourOfDay, minute) -> {
                    String timeStr = String.format("%02d:%02d", hourOfDay, minute);
                    tvReminderTime.setText(timeStr);
                    prefs.edit().putBoolean("isReminder", true).putString("reminderTime", timeStr).apply();
                    setAlarm(hourOfDay, minute);
                    Toast.makeText(this, "Reminder set for " + timeStr, Toast.LENGTH_SHORT).show();
                }, hour, min, true);

                timePickerDialog.setOnCancelListener(dialog -> switchReminder.setChecked(false));
                timePickerDialog.show();
            } else {
                prefs.edit().putBoolean("isReminder", false).apply();
                cancelAlarm();
                Toast.makeText(this, "Reminder Cancelled", Toast.LENGTH_SHORT).show();
            }
        });

        // Logout & Delete
        btnLogout.setOnClickListener(v -> {
            prefs.edit().clear().apply();
            Intent intent = new Intent(this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });

        btnDeleteAcc.setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setTitle("Delete Account")
                    .setMessage("Are you sure? This is irreversible!")
                    .setPositiveButton("DELETE", (dialog, which) -> {
                        db.deleteUser(userEmail);
                        prefs.edit().clear().apply();
                        startActivity(new Intent(this, MainActivity.class));
                        finish();
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        });

        // Bottom Nav
        BottomNavigationView bottomNav = findViewById(R.id.bottomNavigationView);
        if (bottomNav != null) {
            bottomNav.setSelectedItemId(R.id.nav_setting);
            bottomNav.setOnItemSelectedListener(item -> {
                int id = item.getItemId();
                if (id == R.id.nav_home) {
                    startActivity(new Intent(getApplicationContext(), DashboardActivity.class));
                    overridePendingTransition(0, 0);
                    return true;
                } else if (id == R.id.nav_budget) {
                    startActivity(new Intent(getApplicationContext(), BudgetManagementActivity.class));
                    overridePendingTransition(0, 0);
                    return true;
                } else if (id == R.id.nav_report) {
                    startActivity(new Intent(getApplicationContext(), ReportActivity.class));
                    overridePendingTransition(0, 0);
                    return true;
                }
                return id == R.id.nav_setting;
            });
        }
    }

    private void setAlarm(int hour, int minute) {
        AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
        Intent intent = new Intent(this, ReminderReceiver.class);
        PendingIntent pendingIntent = PendingIntent.getBroadcast(this, 0, intent, PendingIntent.FLAG_IMMUTABLE);
        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.HOUR_OF_DAY, hour);
        calendar.set(Calendar.MINUTE, minute);
        calendar.set(Calendar.SECOND, 0);
        if (calendar.getTimeInMillis() < System.currentTimeMillis()) calendar.add(Calendar.DAY_OF_MONTH, 1);
        alarmManager.setRepeating(AlarmManager.RTC_WAKEUP, calendar.getTimeInMillis(), AlarmManager.INTERVAL_DAY, pendingIntent);
    }

    private void cancelAlarm() {
        AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
        Intent intent = new Intent(this, ReminderReceiver.class);
        PendingIntent pendingIntent = PendingIntent.getBroadcast(this, 0, intent, PendingIntent.FLAG_IMMUTABLE);
        alarmManager.cancel(pendingIntent);
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            CharSequence name = "Daily Reminder";
            String description = "Channel for daily expense tracking reminders";
            int importance = NotificationManager.IMPORTANCE_DEFAULT;
            NotificationChannel channel = new NotificationChannel("daily_reminder", name, importance);
            channel.setDescription(description);
            NotificationManager notificationManager = getSystemService(NotificationManager.class);
            notificationManager.createNotificationChannel(channel);
        }
    }
}