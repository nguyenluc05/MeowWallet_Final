package com.example.meowwallet;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.Calendar;

public class AddExpenseActivity extends AppCompatActivity {

    EditText etAmount, etNote;
    Spinner spinnerType;
    TextView tvDate, tvTime;
    LinearLayout btnPickDate, btnPickTime;
    Button btnSave, btnCancel;
    RadioButton rbExpense, rbIncome; // Mới
    DatabaseHelper db;

    String[] categories = {"General", "Food", "Transport", "Shopping", "Bills", "Entertainment", "Salary", "Bonus"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_expense);

        db = new DatabaseHelper(this);

        // Ánh xạ
        etAmount = findViewById(R.id.etAmount);
        etNote = findViewById(R.id.etNote);
        spinnerType = findViewById(R.id.spinnerType);
        tvDate = findViewById(R.id.tvDateSelect);
        tvTime = findViewById(R.id.tvTimeSelect);
        btnPickDate = findViewById(R.id.btnPickDate);
        btnPickTime = findViewById(R.id.btnPickTime);
        btnSave = findViewById(R.id.btnSave);
        btnCancel = findViewById(R.id.btnCancel);
        rbExpense = findViewById(R.id.rbExpense);
        rbIncome = findViewById(R.id.rbIncome);

        // Setup Spinner
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, categories);
        spinnerType.setAdapter(adapter);

        // Setup Thời gian hiện tại
        final Calendar calendar = Calendar.getInstance();
        updateDateTimeDisplay(calendar);

        // Chọn Ngày
        btnPickDate.setOnClickListener(v -> {
            new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
                calendar.set(Calendar.YEAR, year);
                calendar.set(Calendar.MONTH, month);
                calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth);
                updateDateTimeDisplay(calendar);
            }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).show();
        });

        // Chọn Giờ (Mới)
        btnPickTime.setOnClickListener(v -> {
            new TimePickerDialog(this, (view, hourOfDay, minute) -> {
                calendar.set(Calendar.HOUR_OF_DAY, hourOfDay);
                calendar.set(Calendar.MINUTE, minute);
                updateDateTimeDisplay(calendar);
            }, calendar.get(Calendar.HOUR_OF_DAY), calendar.get(Calendar.MINUTE), true).show();
        });

        btnSave.setOnClickListener(v -> saveTransaction(calendar));
        btnCancel.setOnClickListener(v -> finish());
    }

    private void updateDateTimeDisplay(Calendar cal) {
        int month = cal.get(Calendar.MONTH) + 1;
        tvDate.setText(cal.get(Calendar.DAY_OF_MONTH) + "/" + month + "/" + cal.get(Calendar.YEAR));
        String minute = cal.get(Calendar.MINUTE) < 10 ? "0" + cal.get(Calendar.MINUTE) : "" + cal.get(Calendar.MINUTE);
        tvTime.setText(cal.get(Calendar.HOUR_OF_DAY) + ":" + minute);
    }

    private void saveTransaction(Calendar cal) {
        String amountStr = etAmount.getText().toString();
        String note = etNote.getText().toString();
        String type = spinnerType.getSelectedItem().toString();
        boolean isIncome = rbIncome.isChecked(); // Kiểm tra xem đang chọn Income hay Expense

        SharedPreferences prefs = getSharedPreferences("UserSession", MODE_PRIVATE);
        String userEmail = prefs.getString("email", "");

        if (amountStr.isEmpty()) {
            Toast.makeText(this, "Please enter amount", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            double amount = Double.parseDouble(amountStr);

            // Format ngày tháng chuẩn DB: yyyy-MM-dd HH:mm
            String month = (cal.get(Calendar.MONTH) + 1) < 10 ? "0" + (cal.get(Calendar.MONTH) + 1) : "" + (cal.get(Calendar.MONTH) + 1);
            String day = cal.get(Calendar.DAY_OF_MONTH) < 10 ? "0" + cal.get(Calendar.DAY_OF_MONTH) : "" + cal.get(Calendar.DAY_OF_MONTH);
            String hour = cal.get(Calendar.HOUR_OF_DAY) < 10 ? "0" + cal.get(Calendar.HOUR_OF_DAY) : "" + cal.get(Calendar.HOUR_OF_DAY);
            String minute = cal.get(Calendar.MINUTE) < 10 ? "0" + cal.get(Calendar.MINUTE) : "" + cal.get(Calendar.MINUTE);

            String dbDate = cal.get(Calendar.YEAR) + "-" + month + "-" + day + " " + hour + ":" + minute;

            boolean success = db.addExpense(amount, type, dbDate, note, userEmail, isIncome);
            if (success) {
                Toast.makeText(this, "Saved Successfully!", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Save Failed", Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }
}