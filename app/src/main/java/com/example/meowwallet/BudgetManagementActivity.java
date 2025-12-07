package com.example.meowwallet;

import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import java.util.ArrayList;
import java.util.Calendar;

public class BudgetManagementActivity extends AppCompatActivity {

    RecyclerView recyclerView;
    FloatingActionButton btnAdd;
    TextView tvRemainingTotal, tvTotalSet;
    DatabaseHelper db;
    ArrayList<Budget> budgetList;
    BudgetAdapter adapter;
    String userEmail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_budget_management);

        db = new DatabaseHelper(this);
        SharedPreferences prefs = getSharedPreferences("UserSession", MODE_PRIVATE);
        userEmail = prefs.getString("email", "");

        recyclerView = findViewById(R.id.rvBudgets);
        btnAdd = findViewById(R.id.btnAddBudget);
        tvRemainingTotal = findViewById(R.id.tvRemainingTotal);
        tvTotalSet = findViewById(R.id.tvTotalBudgetSet);

        budgetList = new ArrayList<>();
        adapter = new BudgetAdapter(this, budgetList);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        btnAdd.setOnClickListener(v -> startActivity(new Intent(this, AddBudgetActivity.class)));

        // --- XỬ LÝ THANH ĐIỀU HƯỚNG (BUDGET) ---
        BottomNavigationView bottomNav = findViewById(R.id.bottomNavigationView);
        bottomNav.setSelectedItemId(R.id.nav_budget); // Đánh dấu Budget

        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                startActivity(new Intent(getApplicationContext(), DashboardActivity.class));
                overridePendingTransition(0, 0);
                return true;
            } else if (id == R.id.nav_budget) {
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
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadData();
        // Reset nút Budget khi quay lại
        BottomNavigationView bottomNav = findViewById(R.id.bottomNavigationView);
        if(bottomNav != null) bottomNav.setSelectedItemId(R.id.nav_budget);
    }

    private void loadData() {
        budgetList.clear();
        Cursor cursor = db.getBudgets(userEmail);
        double totalBudgetSet = 0;
        double totalSpent = 0;

        Calendar cal = Calendar.getInstance();
        int month = cal.get(Calendar.MONTH) + 1;
        String strMonth = (month < 10) ? "0" + month : "" + month;
        String strYear = String.valueOf(cal.get(Calendar.YEAR));

        if (cursor != null && cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow("id"));
                String name = cursor.getString(cursor.getColumnIndexOrThrow("name"));
                String category = cursor.getString(cursor.getColumnIndexOrThrow("category"));
                double limit = cursor.getDouble(cursor.getColumnIndexOrThrow("limit_amount"));
                String term = cursor.getString(cursor.getColumnIndexOrThrow("term"));

                Budget budget = new Budget(id, name, category, limit, term);
                double spent = db.getSpentAmountByCategory(category, userEmail, strMonth, strYear);
                budget.setSpentAmount(spent);

                budgetList.add(budget);
                totalBudgetSet += limit;
                totalSpent += spent;

            } while (cursor.moveToNext());
            cursor.close();
        }
        adapter.notifyDataSetChanged();

        tvTotalSet.setText(String.format("Total Budget Set: %,.0f VND", totalBudgetSet));
        double remaining = totalBudgetSet - totalSpent;
        tvRemainingTotal.setText(String.format("%,.0f VND", remaining));
    }
}