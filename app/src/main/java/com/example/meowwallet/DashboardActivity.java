package com.example.meowwallet;

import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import java.util.ArrayList;
import java.util.Calendar;

public class DashboardActivity extends AppCompatActivity {

    TextView tvTotalExpense, tvBalance, tvWelcomeName, tvCurrentMonth, btnSeeAll;
    FloatingActionButton btnAdd;
    TextView btnViewReport, btnManageBudget;
    RecyclerView recyclerView;

    DatabaseHelper db;
    ArrayList<Expense> expenseList;
    ExpenseAdapter adapter;
    String userEmail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        try {
            setContentView(R.layout.activity_dashboard);

            db = new DatabaseHelper(this);
            SharedPreferences prefs = getSharedPreferences("UserSession", MODE_PRIVATE);
            userEmail = prefs.getString("email", "Guest");

            // Ánh xạ View
            tvTotalExpense = findViewById(R.id.tvTotalExpense);
            tvBalance = findViewById(R.id.tvBalance);
            tvWelcomeName = findViewById(R.id.tvWelcomeName);
            tvCurrentMonth = findViewById(R.id.tvCurrentMonth);
            btnAdd = findViewById(R.id.btnAddExpense);
            recyclerView = findViewById(R.id.recyclerView);
            btnViewReport = findViewById(R.id.btnViewReport);
            btnManageBudget = findViewById(R.id.btnManageBudget);
            btnSeeAll = findViewById(R.id.btnSeeAll);

            if (db != null) {
                String fullName = db.getUserName(userEmail);
                tvWelcomeName.setText(fullName);
            }

            expenseList = new ArrayList<>();
            adapter = new ExpenseAdapter(this, expenseList);
            recyclerView.setLayoutManager(new LinearLayoutManager(this));
            recyclerView.setAdapter(adapter);

            loadDataByCurrentMonth();

            // Các sự kiện Click cũ
            btnAdd.setOnClickListener(v -> startActivity(new Intent(DashboardActivity.this, AddExpenseActivity.class)));

            btnViewReport.setOnClickListener(v -> {
                Intent intent = new Intent(DashboardActivity.this, ReportActivity.class);
                startActivity(intent);
            });

            btnManageBudget.setOnClickListener(v -> {
                Intent intent = new Intent(DashboardActivity.this, BudgetManagementActivity.class);
                startActivity(intent);
            });

            if (btnSeeAll != null) {
                btnSeeAll.setOnClickListener(v -> {
                    Intent intent = new Intent(DashboardActivity.this, TransactionListActivity.class);
                    startActivity(intent);
                });
            }

            // --- XỬ LÝ THANH ĐIỀU HƯỚNG (HOME) ---
            BottomNavigationView bottomNav = findViewById(R.id.bottomNavigationView);
            bottomNav.setSelectedItemId(R.id.nav_home); // Đánh dấu Home

            bottomNav.setOnItemSelectedListener(item -> {
                int id = item.getItemId();
                if (id == R.id.nav_home) {
                    return true;
                } else if (id == R.id.nav_budget) {
                    startActivity(new Intent(getApplicationContext(), BudgetManagementActivity.class));
                    overridePendingTransition(0, 0);
                    return true;
                } else if (id == R.id.nav_report) {
                    startActivity(new Intent(getApplicationContext(), ReportActivity.class));
                    overridePendingTransition(0, 0);
                    return true;
                } else if (id == R.id.nav_setting) {
                    startActivity(new Intent(getApplicationContext(), SettingActivity.class));
                    overridePendingTransition(0, 0);
                    return true;
                }
                return false;
            });

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadDataByCurrentMonth();
        // Reset lại nút Home khi quay về Dashboard
        BottomNavigationView bottomNav = findViewById(R.id.bottomNavigationView);
        if (bottomNav != null) bottomNav.setSelectedItemId(R.id.nav_home);
    }

    private void loadDataByCurrentMonth() {
        if (db == null) return;
        try {
            Calendar calendar = Calendar.getInstance();
            int month = calendar.get(Calendar.MONTH) + 1;
            int year = calendar.get(Calendar.YEAR);
            String strMonth = (month < 10) ? "0" + month : String.valueOf(month);
            String strYear = String.valueOf(year);

            if (tvCurrentMonth != null) tvCurrentMonth.setText("November >");

            double totalExpense = db.getTotalExpenseByMonth(userEmail, strMonth, strYear);
            if (tvTotalExpense != null) tvTotalExpense.setText(String.format("%,.0f VND", totalExpense));

            double totalIncome = db.getTotalIncomeByMonth(userEmail, strMonth, strYear);
            double balance = totalIncome - totalExpense;
            if (tvBalance != null) tvBalance.setText(String.format("%,.0f VND", balance));

            expenseList.clear();
            Cursor cursor = db.getExpensesByMonth(userEmail, strMonth, strYear);
            if (cursor != null) {
                if (cursor.moveToFirst()) {
                    do {
                        int id = cursor.getInt(cursor.getColumnIndexOrThrow("id"));
                        double amount = cursor.getDouble(cursor.getColumnIndexOrThrow("amount"));
                        String type = cursor.getString(cursor.getColumnIndexOrThrow("type"));
                        String date = cursor.getString(cursor.getColumnIndexOrThrow("date"));
                        String note = cursor.getString(cursor.getColumnIndexOrThrow("note"));
                        int isIncomeInt = cursor.getInt(cursor.getColumnIndexOrThrow("is_income"));
                        boolean isIncome = (isIncomeInt == 1);
                        expenseList.add(new Expense(id, amount, type, date, note, isIncome));
                    } while (cursor.moveToNext());
                }
                cursor.close();
            }
            if (adapter != null) adapter.notifyDataSetChanged();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}