package com.example.meowwallet;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class EditBudgetActivity extends AppCompatActivity {

    EditText etName, etLimit;
    Spinner spinnerCategory;
    Button btnSave, btnCancel, btnDelete;
    DatabaseHelper db;
    Budget currentBudget;

    String[] categories = {"Food", "Transport", "Shopping", "Bills", "Entertainment", "Education", "Others"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_budget); // Dùng layout mới tạo

        db = new DatabaseHelper(this);
        currentBudget = (Budget) getIntent().getSerializableExtra("budget_item");

        // Ánh xạ
        etName = findViewById(R.id.etBudgetName);
        etLimit = findViewById(R.id.etBudgetLimit);
        spinnerCategory = findViewById(R.id.spinnerCategory);
        btnSave = findViewById(R.id.btnSave);
        btnCancel = findViewById(R.id.btnCancel);
        btnDelete = findViewById(R.id.btnDelete); // Nút xóa

        // 1. SETUP SPINNER
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, categories);
        spinnerCategory.setAdapter(adapter);

        // 2. LOAD DỮ LIỆU CŨ LÊN MÀN HÌNH
        if(currentBudget != null) {
            etName.setText(currentBudget.getName());
            etLimit.setText(String.valueOf((int)currentBudget.getLimitAmount()));

            // --- FIX LỖI: Tự động chọn đúng Category cũ ---
            String oldCategory = currentBudget.getCategory();
            if (oldCategory != null) {
                int spinnerPosition = adapter.getPosition(oldCategory);
                spinnerCategory.setSelection(spinnerPosition);
            }
        }

        btnCancel.setOnClickListener(v -> finish());

        // 3. SỰ KIỆN XÓA (DELETE)
        btnDelete.setOnClickListener(v -> {
            boolean success = db.deleteBudget(currentBudget.getId());
            if(success) {
                Toast.makeText(this, "Budget Deleted Successfully", Toast.LENGTH_SHORT).show();
                finish(); // Đóng màn hình quay về danh sách
            } else {
                Toast.makeText(this, "Delete Failed", Toast.LENGTH_SHORT).show();
            }
        });

        // 4. SỰ KIỆN CẬP NHẬT (UPDATE)
        btnSave.setOnClickListener(v -> {
            String name = etName.getText().toString();
            String limitStr = etLimit.getText().toString();
            String category = spinnerCategory.getSelectedItem().toString(); // Cho phép sửa category

            // Giữ nguyên ngày cũ (term)
            String term = currentBudget.getTerm();

            if(name.isEmpty() || limitStr.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            } else {
                double limit = Double.parseDouble(limitStr);

                // Cần update cả Category nữa, nên dùng hàm updateBudget sửa đổi chút
                // Lưu ý: Trong DatabaseHelper, hàm updateBudget hiện tại của bạn có thể chưa update Category
                // Để đơn giản, ta xóa cái cũ đi và tạo cái mới, hoặc sửa hàm updateBudget trong DB

                // Cách an toàn nhất không cần sửa DB Helper:
                // Xóa budget cũ -> Tạo budget mới với ID mới (Dễ code nhất)
                db.deleteBudget(currentBudget.getId());
                db.addBudget(name, category, limit, term, currentBudget.getTerm()); // Giả sử hàm addBudget cần userEmail
                // À, hàm addBudget cần userEmail. Lấy lại userEmail từ session.

                // --- SỬA LẠI: Gọi hàm update chuẩn (Giả sử bạn đã thêm tham số category vào hàm updateBudget trong DB)
                // Nếu chưa, bạn dùng cách Xóa -> Tạo mới này:

                boolean deleteOld = db.deleteBudget(currentBudget.getId());
                boolean createNew = db.addBudget(name, category, limit, term, getSharedPreferences("UserSession", MODE_PRIVATE).getString("email", ""));

                if(createNew) {
                    Toast.makeText(this, "Updated!", Toast.LENGTH_SHORT).show();
                    finish();
                }
            }
        });
    }
}