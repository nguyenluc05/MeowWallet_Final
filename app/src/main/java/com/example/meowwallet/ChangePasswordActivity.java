package com.example.meowwallet;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class ChangePasswordActivity extends AppCompatActivity {

    EditText etOld, etNew, etConfirm;
    Button btnUpdate;
    TextView btnBack;
    DatabaseHelper db;
    String userEmail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_change_password);

        db = new DatabaseHelper(this);
        SharedPreferences prefs = getSharedPreferences("UserSession", MODE_PRIVATE);
        userEmail = prefs.getString("email", "");

        etOld = findViewById(R.id.etOldPass);
        etNew = findViewById(R.id.etNewPass);
        etConfirm = findViewById(R.id.etConfirmPass);
        btnUpdate = findViewById(R.id.btnUpdatePass);
        btnBack = findViewById(R.id.btnBack);

        btnUpdate.setOnClickListener(v -> {
            String oldPass = etOld.getText().toString();
            String newPass = etNew.getText().toString();
            String confirmPass = etConfirm.getText().toString();

            if (oldPass.isEmpty() || newPass.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            // 1. Kiểm tra mật khẩu cũ
            String currentDbPass = db.getPassword(userEmail);
            if (!currentDbPass.equals(oldPass)) {
                Toast.makeText(this, "Current password is incorrect", Toast.LENGTH_SHORT).show();
                return;
            }

            // 2. Kiểm tra xác nhận mật khẩu mới
            if (!newPass.equals(confirmPass)) {
                Toast.makeText(this, "Passwords do not match", Toast.LENGTH_SHORT).show();
                return;
            }

            // 3. Cập nhật
            boolean success = db.updatePassword(userEmail, newPass);
            if (success) {
                Toast.makeText(this, "Password Changed! Please login again.", Toast.LENGTH_LONG).show();

                // Logout bắt đăng nhập lại cho bảo mật
                prefs.edit().clear().apply();
                Intent intent = new Intent(ChangePasswordActivity.this, MainActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
            } else {
                Toast.makeText(this, "Update Failed", Toast.LENGTH_SHORT).show();
            }
        });

        btnBack.setOnClickListener(v -> finish());
    }
}