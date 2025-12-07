package com.example.meowwallet;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;

public class MainActivity extends AppCompatActivity {

    EditText etEmail, etPass;
    AppCompatButton btnLogin;
    TextView tvRegisterLink;
    DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        db = new DatabaseHelper(this);
        etEmail = findViewById(R.id.etLoginEmail);
        etPass = findViewById(R.id.etLoginPass);
        btnLogin = findViewById(R.id.btnLogin);
        tvRegisterLink = findViewById(R.id.tvRegisterLink);

        // Kiểm tra phiên đăng nhập cũ
        SharedPreferences prefs = getSharedPreferences("UserSession", MODE_PRIVATE);
        if (prefs.contains("email")) {
            startActivity(new Intent(MainActivity.this, DashboardActivity.class));
            finish();
        }

        btnLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String email = etEmail.getText().toString().trim();
                String pass = etPass.getText().toString().trim();

                if(email.equals("") || pass.equals("")) {
                    Toast.makeText(MainActivity.this, "Please enter complete information", Toast.LENGTH_SHORT).show();
                } else {
                    if(db.checkUser(email, pass)) {
                        Toast.makeText(MainActivity.this, "Log in successfully!", Toast.LENGTH_SHORT).show();

                        // LƯU EMAIL USER VÀO BỘ NHỚ
                        SharedPreferences.Editor editor = getSharedPreferences("UserSession", MODE_PRIVATE).edit();
                        editor.putString("email", email);
                        editor.apply();

                        Intent intent = new Intent(MainActivity.this, DashboardActivity.class);
                        startActivity(intent);
                        finish();
                    } else {
                        Toast.makeText(MainActivity.this, "Incorrect login information", Toast.LENGTH_SHORT).show();
                    }
                }
            }
        });

        tvRegisterLink.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, RegisterActivity.class)));
    }
}