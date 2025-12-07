package com.example.meowwallet;

import android.app.DatePickerDialog;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.Calendar;

public class AddBudgetActivity extends AppCompatActivity {

    EditText etName, etLimit;
    Spinner spinnerCategory;
    TextView tvDate;
    LinearLayout btnPickDate;
    Button btnSave, btnCancel;
    DatabaseHelper db;

    String[] categories = {"Food", "Transport", "Shopping", "Bills", "Entertainment", "Education", "Others"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_budget);

        db = new DatabaseHelper(this);

        // Ánh xạ
        etName = findViewById(R.id.etBudgetName);
        etLimit = findViewById(R.id.etBudgetLimit);
        spinnerCategory = findViewById(R.id.spinnerCategory);
        tvDate = findViewById(R.id.tvDateSelect);
        btnPickDate = findViewById(R.id.btnPickDate);
        btnSave = findViewById(R.id.btnSave);
        btnCancel = findViewById(R.id.btnCancel);

        // 1. Setup Spinner
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, categories);
        spinnerCategory.setAdapter(adapter);

        // 2. Setup Ngày (Mặc định là hôm nay)
        final Calendar calendar = Calendar.getInstance();
        updateDateDisplay(calendar);

        // 3. Sự kiện chọn ngày
        btnPickDate.setOnClickListener(v -> {
            new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
                calendar.set(Calendar.YEAR, year);
                calendar.set(Calendar.MONTH, month);
                calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth);
                updateDateDisplay(calendar);
            }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).show();
        });

        btnCancel.setOnClickListener(v -> finish());

        btnSave.setOnClickListener(v -> {
            String name = etName.getText().toString();
            String limitStr = etLimit.getText().toString();
            String category = spinnerCategory.getSelectedItem().toString();
            String dateStr = tvDate.getText().toString(); // Lấy ngày làm Term

            SharedPreferences prefs = getSharedPreferences("UserSession", MODE_PRIVATE);
            String userEmail = prefs.getString("email", "");

            if(name.isEmpty() || limitStr.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            } else {
                try {
                    double limit = Double.parseDouble(limitStr);
                    // Lưu ngày chọn vào cột Term
                    boolean success = db.addBudget(name, category, limit, dateStr, userEmail);
                    if(success) {
                        Toast.makeText(this, "Budget Created!", Toast.LENGTH_SHORT).show();
                        finish();
                    } else {
                        Toast.makeText(this, "Failed to create", Toast.LENGTH_SHORT).show();
                    }
                } catch (Exception e) {
                    Toast.makeText(this, "Invalid number format", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    private void updateDateDisplay(Calendar cal) {
        int month = cal.get(Calendar.MONTH) + 1;
        // Format dd/MM/yyyy
        tvDate.setText(cal.get(Calendar.DAY_OF_MONTH) + "/" + month + "/" + cal.get(Calendar.YEAR));
    }
}