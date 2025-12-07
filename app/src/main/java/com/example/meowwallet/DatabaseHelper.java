package com.example.meowwallet;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    public static final String DATABASE_NAME = "MeowWallet.db";
    public static final int DATABASE_VERSION = 8; // TĂNG VERSION LÊN 8

    // --- BẢNG USERS ---
    public static final String TABLE_USERS = "users";
    public static final String COL_EMAIL = "email";
    public static final String COL_PASSWORD = "password";
    public static final String COL_FULLNAME = "fullname";
    // CÁC CỘT MỚI CHO PROFILE
    public static final String COL_PHONE = "phone";
    public static final String COL_DOB = "dob";       // Date of Birth
    public static final String COL_IMAGE = "image_uri"; // Đường dẫn ảnh

    // --- BẢNG EXPENSES & BUDGETS (Giữ nguyên) ---
    public static final String TABLE_EXPENSES = "expenses";
    public static final String COL_ID = "id";
    public static final String COL_AMOUNT = "amount";
    public static final String COL_TYPE = "type";
    public static final String COL_DATE = "date";
    public static final String COL_NOTE = "note";
    public static final String COL_USER = "user_email";
    public static final String COL_IS_INCOME = "is_income";

    public static final String TABLE_BUDGETS = "budgets";
    public static final String COL_BUDGET_ID = "id";
    public static final String COL_BUDGET_NAME = "name";
    public static final String COL_BUDGET_CATEGORY = "category";
    public static final String COL_BUDGET_LIMIT = "limit_amount";
    public static final String COL_BUDGET_TERM = "term";
    public static final String COL_BUDGET_USER = "user_email";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        db.execSQL("CREATE TABLE " + TABLE_USERS + " (" +
                COL_EMAIL + " TEXT PRIMARY KEY, " +
                COL_PASSWORD + " TEXT, " +
                COL_FULLNAME + " TEXT, " +
                COL_PHONE + " TEXT, " +
                COL_DOB + " TEXT, " +
                COL_IMAGE + " TEXT)");


        db.execSQL("CREATE TABLE " + TABLE_EXPENSES + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_AMOUNT + " REAL, " +
                COL_TYPE + " TEXT, " +
                COL_DATE + " TEXT, " +
                COL_NOTE + " TEXT, " +
                COL_USER + " TEXT, " +
                COL_IS_INCOME + " INTEGER)");


        db.execSQL("CREATE TABLE " + TABLE_BUDGETS + " (" +
                COL_BUDGET_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_BUDGET_NAME + " TEXT, " +
                COL_BUDGET_CATEGORY + " TEXT, " +
                COL_BUDGET_LIMIT + " REAL, " +
                COL_BUDGET_TERM + " TEXT, " +
                COL_BUDGET_USER + " TEXT)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_EXPENSES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_BUDGETS);
        onCreate(db);
    }

    // ==================== USER MANAGEMENT ====================

    public boolean insertUser(String fullname, String email, String password) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put(COL_FULLNAME, fullname);
        contentValues.put(COL_EMAIL, email);
        contentValues.put(COL_PASSWORD, password);
        long result = db.insert(TABLE_USERS, null, contentValues);
        return result != -1;
    }

    public boolean checkUser(String email, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_USERS + " WHERE " + COL_EMAIL + " = ? AND " + COL_PASSWORD + " = ?", new String[]{email, password});
        boolean exists = cursor.getCount() > 0;
        cursor.close();
        return exists;
    }

    // Hàm lấy thông tin chi tiết User
    public Cursor getUserDetails(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE_USERS + " WHERE " + COL_EMAIL + " = ?", new String[]{email});
    }

    public String getUserName(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT " + COL_FULLNAME + " FROM " + TABLE_USERS + " WHERE " + COL_EMAIL + " = ?", new String[]{email});
        String name = "User";
        if (cursor.moveToFirst()) name = cursor.getString(0);
        cursor.close();
        return name;
    }

    public boolean checkEmail(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_USERS + " WHERE " + COL_EMAIL + " = ?", new String[]{email});
        boolean exists = cursor.getCount() > 0;
        cursor.close();
        return exists;
    }

    // --- CẬP NHẬT PROFILE ĐẦY ĐỦ ---
    public boolean updateUserProfile(String email, String fullName, String phone, String dob, String imageUri) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_FULLNAME, fullName);
        values.put(COL_PHONE, phone);
        values.put(COL_DOB, dob);
        // Chỉ cập nhật ảnh nếu có đường dẫn mới (khác null)
        if (imageUri != null && !imageUri.isEmpty()) {
            values.put(COL_IMAGE, imageUri);
        }
        long result = db.update(TABLE_USERS, values, COL_EMAIL + "=?", new String[]{email});
        return result != -1;
    }

    public boolean updatePassword(String email, String newPassword) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_PASSWORD, newPassword);
        long result = db.update(TABLE_USERS, values, COL_EMAIL + "=?", new String[]{email});
        return result != -1;
    }

    public String getPassword(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT " + COL_PASSWORD + " FROM " + TABLE_USERS + " WHERE " + COL_EMAIL + " = ?", new String[]{email});
        if (cursor.moveToFirst()) {
            String pass = cursor.getString(0);
            cursor.close();
            return pass;
        }
        cursor.close();
        return "";
    }

    public boolean deleteUser(String email) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_EXPENSES, COL_USER + "=?", new String[]{email});
        db.delete(TABLE_BUDGETS, COL_BUDGET_USER + "=?", new String[]{email});
        long result = db.delete(TABLE_USERS, COL_EMAIL + "=?", new String[]{email});
        return result != -1;
    }

    // ... (Các hàm Expenses, Budgets giữ nguyên như cũ, bạn copy từ file cũ vào đây) ...
    // Để tiết kiệm không gian, tôi không in lại các hàm Expenses/Budgets ở đây,
    // nhưng bạn hãy giữ nguyên chúng nhé!

    // --- COPY LẠI CÁC HÀM CŨ VÀO DƯỚI ĐÂY ---
    // addExpense, searchExpenses, getAllExpenses, getTotalExpenseByMonth,
    // getTotalIncomeByMonth, getExpensesByMonth, getCategoryStats,
    // addBudget, getBudgets, updateBudget, deleteBudget, getSpentAmountByCategory...

    // Nếu bạn cần tôi in lại Full 100% cả file dài thì báo tôi nhé.
    public boolean addExpense(double amount, String type, String date, String note, String userEmail, boolean isIncome) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put(COL_AMOUNT, amount);
        contentValues.put(COL_TYPE, type);
        contentValues.put(COL_DATE, date);
        contentValues.put(COL_NOTE, note);
        contentValues.put(COL_USER, userEmail);
        contentValues.put(COL_IS_INCOME, isIncome ? 1 : 0);
        return db.insert(TABLE_EXPENSES, null, contentValues) != -1;
    }

    public double getTotalExpenseByMonth(String userEmail, String month, String year) {
        SQLiteDatabase db = this.getReadableDatabase();
        String sql = "SELECT SUM(" + COL_AMOUNT + ") FROM " + TABLE_EXPENSES + " WHERE " + COL_USER + " = ? AND strftime('%m', " + COL_DATE + ") = ? AND strftime('%Y', " + COL_DATE + ") = ? AND " + COL_IS_INCOME + " = 0";
        Cursor cursor = db.rawQuery(sql, new String[]{userEmail, month, year});
        double total = 0;
        if (cursor.moveToFirst()) total = cursor.getDouble(0);
        cursor.close();
        return total;
    }

    public double getTotalIncomeByMonth(String userEmail, String month, String year) {
        SQLiteDatabase db = this.getReadableDatabase();
        String sql = "SELECT SUM(" + COL_AMOUNT + ") FROM " + TABLE_EXPENSES + " WHERE " + COL_USER + " = ? AND strftime('%m', " + COL_DATE + ") = ? AND strftime('%Y', " + COL_DATE + ") = ? AND " + COL_IS_INCOME + " = 1";
        Cursor cursor = db.rawQuery(sql, new String[]{userEmail, month, year});
        double total = 0;
        if (cursor.moveToFirst()) total = cursor.getDouble(0);
        cursor.close();
        return total;
    }

    public Cursor getExpensesByMonth(String userEmail, String month, String year) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE_EXPENSES + " WHERE " + COL_USER + " = ? AND strftime('%m', " + COL_DATE + ") = ? AND strftime('%Y', " + COL_DATE + ") = ? ORDER BY " + COL_DATE + " DESC, " + COL_ID + " DESC", new String[]{userEmail, month, year});
    }

    public Cursor searchExpenses(String keyword, String userEmail) {
        SQLiteDatabase db = this.getReadableDatabase();
        String searchArgs = "%" + keyword + "%";
        return db.rawQuery("SELECT * FROM " + TABLE_EXPENSES + " WHERE " + COL_USER + " = ? AND (" + COL_NOTE + " LIKE ? OR " + COL_TYPE + " LIKE ? ) ORDER BY " + COL_DATE + " DESC, " + COL_ID + " DESC", new String[]{userEmail, searchArgs, searchArgs});
    }

    public Cursor getAllExpenses(String userEmail) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE_EXPENSES + " WHERE " + COL_USER + " = ? ORDER BY " + COL_DATE + " DESC, " + COL_ID + " DESC", new String[]{userEmail});
    }

    public Cursor getCategoryStats(String userEmail, String month, String year) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT " + COL_TYPE + ", SUM(" + COL_AMOUNT + ") as total FROM " + TABLE_EXPENSES + " WHERE " + COL_USER + " = ? AND strftime('%m', " + COL_DATE + ") = ? AND strftime('%Y', " + COL_DATE + ") = ? AND " + COL_IS_INCOME + " = 0 GROUP BY " + COL_TYPE + " ORDER BY total DESC", new String[]{userEmail, month, year});
    }

    public boolean addBudget(String name, String category, double limit, String term, String userEmail) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_BUDGET_NAME, name);
        values.put(COL_BUDGET_CATEGORY, category);
        values.put(COL_BUDGET_LIMIT, limit);
        values.put(COL_BUDGET_TERM, term);
        values.put(COL_BUDGET_USER, userEmail);
        return db.insert(TABLE_BUDGETS, null, values) != -1;
    }

    public Cursor getBudgets(String userEmail) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE_BUDGETS + " WHERE " + COL_BUDGET_USER + " = ?", new String[]{userEmail});
    }

    public boolean updateBudget(int id, String name, double limit, String term) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_BUDGET_NAME, name);
        values.put(COL_BUDGET_LIMIT, limit);
        values.put(COL_BUDGET_TERM, term);
        return db.update(TABLE_BUDGETS, values, "id=?", new String[]{String.valueOf(id)}) != -1;
    }

    public boolean deleteBudget(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        return db.delete(TABLE_BUDGETS, "id=?", new String[]{String.valueOf(id)}) != -1;
    }

    public double getSpentAmountByCategory(String category, String userEmail, String month, String year) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT SUM(" + COL_AMOUNT + ") FROM " + TABLE_EXPENSES + " WHERE " + COL_USER + " = ? AND " + COL_TYPE + " = ? AND " + COL_IS_INCOME + " = 0 AND strftime('%m', " + COL_DATE + ") = ? AND strftime('%Y', " + COL_DATE + ") = ?", new String[]{userEmail, category, month, year});
        double total = 0;
        if (cursor.moveToFirst()) total = cursor.getDouble(0);
        cursor.close();
        return total;
    }

    public boolean resetUserData(String email) {
        SQLiteDatabase db = this.getWritableDatabase();
        // Xóa hết chi tiêu
        int deletedExpenses = db.delete(TABLE_EXPENSES, COL_USER + "=?", new String[]{email});
        // Xóa hết ngân sách
        int deletedBudgets = db.delete(TABLE_BUDGETS, COL_BUDGET_USER + "=?", new String[]{email});

        // Trả về true nếu có xóa được ít nhất 1 dòng
        return (deletedExpenses > 0 || deletedBudgets > 0);
    }
}