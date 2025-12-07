package com.example.meowwallet;

import android.content.SharedPreferences;
import android.database.Cursor;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;

public class TransactionListActivity extends AppCompatActivity {

    EditText etSearch;
    RecyclerView recyclerView;
    TextView tvTotal;
    ImageView btnBack;

    DatabaseHelper db;
    String userEmail;
    ArrayList<Expense> fullList;
    TransactionHistoryAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_transaction_list);

        db = new DatabaseHelper(this);
        SharedPreferences prefs = getSharedPreferences("UserSession", MODE_PRIVATE);
        userEmail = prefs.getString("email", "");

        etSearch = findViewById(R.id.etSearch);
        recyclerView = findViewById(R.id.rvTransactionList);
        tvTotal = findViewById(R.id.tvTotalSearch);
        btnBack = findViewById(R.id.btnBack);

        fullList = new ArrayList<>();
        adapter = new TransactionHistoryAdapter(this, fullList);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        loadData("");

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                loadData(s.toString());
            }
            @Override
            public void afterTextChanged(Editable s) {}
        });

        btnBack.setOnClickListener(v -> finish());
    }

    private void loadData(String keyword) {
        fullList.clear();
        Cursor cursor;

        if (keyword.isEmpty()) {
            cursor = db.getAllExpenses(userEmail);
        } else {
            cursor = db.searchExpenses(keyword, userEmail);
        }

        double total = 0;

        if (cursor != null && cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow("id"));
                double amount = cursor.getDouble(cursor.getColumnIndexOrThrow("amount"));
                String type = cursor.getString(cursor.getColumnIndexOrThrow("type"));
                String date = cursor.getString(cursor.getColumnIndexOrThrow("date"));
                String note = cursor.getString(cursor.getColumnIndexOrThrow("note"));

                // FIX LỖI: Lấy cột is_income
                int isIncomeInt = cursor.getInt(cursor.getColumnIndexOrThrow("is_income"));
                boolean isIncome = (isIncomeInt == 1);

                // Thêm tham số isIncome vào constructor
                Expense expense = new Expense(id, amount, type, date, note, isIncome);
                fullList.add(expense);

                // Chỉ cộng tổng nếu là chi tiêu (hoặc xử lý logic cộng trừ tùy bạn)
                // Ở đây mình tạm trừ đi nếu là expense, cộng nếu là income để hiển thị số dư thực tế
                if (isIncome) {
                    total += amount;
                } else {
                    total -= amount;
                }

            } while (cursor.moveToNext());
            cursor.close();
        }

        adapter.notifyDataSetChanged();
        tvTotal.setText(String.format("%,.0f VND", total));
    }
}