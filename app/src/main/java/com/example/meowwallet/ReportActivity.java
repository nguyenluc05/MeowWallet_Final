package com.example.meowwallet;

import android.content.ContentValues;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.Calendar;

public class ReportActivity extends AppCompatActivity {

    ImageView btnBack, btnPrev, btnNext;
    TextView tvMonthYear, tvTotalLabel;
    PieChart pieChart;
    RecyclerView recyclerView;
    BottomNavigationView bottomNav;
    AppCompatButton btnExport; // Nút Export

    DatabaseHelper db;
    String userEmail;
    int currentMonth, currentYear;

    ArrayList<CategoryStat> statList;
    ReportAdapter adapter;
    String[] monthNames = {"January", "February", "March", "April", "May", "June", "July", "August", "September", "October", "November", "December"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_report);

        db = new DatabaseHelper(this);
        SharedPreferences prefs = getSharedPreferences("UserSession", MODE_PRIVATE);
        userEmail = prefs.getString("email", "");

        btnBack = findViewById(R.id.btnBack);
        btnPrev = findViewById(R.id.btnPrevMonth);
        btnNext = findViewById(R.id.btnNextMonth);
        tvMonthYear = findViewById(R.id.tvReportMonth);
        tvTotalLabel = findViewById(R.id.tvTotalLabel);
        pieChart = findViewById(R.id.pieChart);
        recyclerView = findViewById(R.id.rvReportDetails);
        bottomNav = findViewById(R.id.bottomNavigationView);
        btnExport = findViewById(R.id.btnExportCSV); // Ánh xạ nút Export

        statList = new ArrayList<>();
        adapter = new ReportAdapter(this, statList);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        Calendar calendar = Calendar.getInstance();
        currentMonth = calendar.get(Calendar.MONTH) + 1;
        currentYear = calendar.get(Calendar.YEAR);

        loadData();

        btnBack.setOnClickListener(v -> finish());

        btnPrev.setOnClickListener(v -> {
            if (currentMonth == 1) {
                currentMonth = 12;
                currentYear--;
            } else {
                currentMonth--;
            }
            loadData();
        });

        btnNext.setOnClickListener(v -> {
            if (currentMonth == 12) {
                currentMonth = 1;
                currentYear++;
            } else {
                currentMonth++;
            }
            loadData();
        });

        // --- SỰ KIỆN XUẤT CSV ---
        btnExport.setOnClickListener(v -> exportToCSV());

        // --- XỬ LÝ THANH ĐIỀU HƯỚNG ---
        if (bottomNav != null) {
            bottomNav.setSelectedItemId(R.id.nav_report);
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
                    return true;
                } else if (id == R.id.nav_setting) {
                    startActivity(new Intent(getApplicationContext(), SettingActivity.class));
                    overridePendingTransition(0, 0);
                    return true;
                }
                return false;
            });
        }
    }

    private void loadData() {
        String monthName = monthNames[currentMonth - 1];
        tvMonthYear.setText(monthName + " " + currentYear);

        String strMonth = (currentMonth < 10) ? "0" + currentMonth : String.valueOf(currentMonth);
        String strYear = String.valueOf(currentYear);

        statList.clear();
        Cursor cursor = db.getCategoryStats(userEmail, strMonth, strYear);
        double totalAmount = 0;
        ArrayList<PieEntry> pieEntries = new ArrayList<>();
        int[] MY_COLORS = {
                Color.rgb(255, 87, 34), Color.rgb(33, 150, 243), Color.rgb(76, 175, 80),
                Color.rgb(255, 193, 7), Color.rgb(156, 39, 176), Color.rgb(96, 125, 139)
        };
        int colorIndex = 0;

        if (cursor != null && cursor.moveToFirst()) {
            do {
                String type = cursor.getString(0);
                double amount = cursor.getDouble(1);
                totalAmount += amount;
                int color = MY_COLORS[colorIndex % MY_COLORS.length];
                colorIndex++;
                statList.add(new CategoryStat(type, amount, color));
                pieEntries.add(new PieEntry((float) amount, type));
            } while (cursor.moveToNext());
            cursor.close();
        }

        for (CategoryStat item : statList) {
            float percent = (float) ((item.getAmount() / totalAmount) * 100);
            item.setPercentage(percent);
        }
        adapter.notifyDataSetChanged();
        tvTotalLabel.setText(String.format("Spending by Category (Total: %,.0f VND)", totalAmount));

        if (pieEntries.size() > 0) {
            PieDataSet dataSet = new PieDataSet(pieEntries, "");
            dataSet.setColors(MY_COLORS);
            dataSet.setValueTextColor(Color.WHITE);
            dataSet.setValueTextSize(12f);
            PieData data = new PieData(dataSet);
            pieChart.setData(data);
            pieChart.getDescription().setEnabled(false);
            pieChart.setCenterText("Expenses");
            pieChart.setCenterTextSize(16f);
            pieChart.animateY(1000);
            pieChart.invalidate();
        } else {
            pieChart.clear();
            pieChart.setNoDataText("No transactions this month");
        }
    }

    // --- HÀM XUẤT CSV ---
    private void exportToCSV() {
        String strMonth = (currentMonth < 10) ? "0" + currentMonth : String.valueOf(currentMonth);
        String strYear = String.valueOf(currentYear);
        String fileName = "MeowWallet_Report_" + strMonth + "_" + strYear + ".csv";

        StringBuilder data = new StringBuilder();
        data.append("Date,Type,Category,Amount,Note\n"); // Tiêu đề cột

        // Lấy dữ liệu chi tiết
        Cursor cursor = db.getExpensesByMonth(userEmail, strMonth, strYear);
        if (cursor != null && cursor.moveToFirst()) {
            do {
                String date = cursor.getString(cursor.getColumnIndexOrThrow("date"));
                int isIncome = cursor.getInt(cursor.getColumnIndexOrThrow("is_income"));
                String type = (isIncome == 1) ? "Income" : "Expense";
                String category = cursor.getString(cursor.getColumnIndexOrThrow("type"));
                double amount = cursor.getDouble(cursor.getColumnIndexOrThrow("amount"));
                String note = cursor.getString(cursor.getColumnIndexOrThrow("note"));

                data.append(date).append(",")
                        .append(type).append(",")
                        .append(category).append(",")
                        .append(amount).append(",")
                        .append(note).append("\n");

            } while (cursor.moveToNext());
            cursor.close();
        } else {
            Toast.makeText(this, "No data to export", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            // Sử dụng MediaStore để lưu file vào thư mục Downloads (Chuẩn Android mới)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                ContentValues contentValues = new ContentValues();
                contentValues.put(MediaStore.MediaColumns.DISPLAY_NAME, fileName);
                contentValues.put(MediaStore.MediaColumns.MIME_TYPE, "text/csv");
                contentValues.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS);

                Uri uri = getContentResolver().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, contentValues);
                if (uri != null) {
                    OutputStream outputStream = getContentResolver().openOutputStream(uri);
                    outputStream.write(data.toString().getBytes());
                    outputStream.close();
                    Toast.makeText(this, "Saved to Downloads: " + fileName, Toast.LENGTH_LONG).show();
                }
            } else {
                // Với Android cũ hơn (ít gặp trên máy ảo mới), dùng cách ghi file thường
                Toast.makeText(this, "Export supported on Android 10+", Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Error exporting: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }
}