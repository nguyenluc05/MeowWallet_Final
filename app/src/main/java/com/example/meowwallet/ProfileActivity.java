package com.example.meowwallet;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.Calendar;

public class ProfileActivity extends AppCompatActivity {

    EditText etEmail, etName, etPhone;
    TextView tvDob, btnBack;
    Button btnSave;
    ImageView imgAvatar;
    LinearLayout btnPickDob;

    DatabaseHelper db;
    String userEmail;
    String selectedImageUri = ""; // Biến lưu đường dẫn ảnh

    private static final int PICK_IMAGE_REQUEST = 1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        db = new DatabaseHelper(this);
        SharedPreferences prefs = getSharedPreferences("UserSession", MODE_PRIVATE);
        userEmail = prefs.getString("email", "");

        // Ánh xạ
        etEmail = findViewById(R.id.etProfileEmail);
        etName = findViewById(R.id.etProfileName);
        etPhone = findViewById(R.id.etProfilePhone);
        tvDob = findViewById(R.id.tvDob);
        btnPickDob = findViewById(R.id.btnPickDob);
        imgAvatar = findViewById(R.id.imgAvatar);
        btnSave = findViewById(R.id.btnSaveProfile);
        btnBack = findViewById(R.id.btnBack);

        // Load dữ liệu cũ
        loadUserData();

        // 1. Chọn ngày sinh
        btnPickDob.setOnClickListener(v -> {
            Calendar cal = Calendar.getInstance();
            new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
                tvDob.setText(dayOfMonth + "/" + (month + 1) + "/" + year);
            }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show();
        });

        // 2. Chọn ảnh từ thư viện
        imgAvatar.setOnClickListener(v -> openImagePicker());

        // 3. Lưu thông tin
        btnSave.setOnClickListener(v -> {
            String newName = etName.getText().toString();
            String phone = etPhone.getText().toString();
            String dob = tvDob.getText().toString();

            if (newName.isEmpty()) {
                Toast.makeText(this, "Name cannot be empty", Toast.LENGTH_SHORT).show();
            } else {
                boolean success = db.updateUserProfile(userEmail, newName, phone, dob, selectedImageUri);
                if (success) {
                    Toast.makeText(this, "Profile Updated Successfully!", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(this, "Update Failed", Toast.LENGTH_SHORT).show();
                }
            }
        });

        btnBack.setOnClickListener(v -> finish());
    }

    private void loadUserData() {
        Cursor cursor = db.getUserDetails(userEmail);
        if (cursor != null && cursor.moveToFirst()) {
            etEmail.setText(userEmail);

            // Lấy dữ liệu từ các cột (Kiểm tra index cẩn thận)
            int idxName = cursor.getColumnIndex("fullname");
            int idxPhone = cursor.getColumnIndex("phone");
            int idxDob = cursor.getColumnIndex("dob");
            int idxImg = cursor.getColumnIndex("image_uri");

            if(idxName != -1) etName.setText(cursor.getString(idxName));
            if(idxPhone != -1) etPhone.setText(cursor.getString(idxPhone));
            if(idxDob != -1) tvDob.setText(cursor.getString(idxDob));

            // Load ảnh
            if(idxImg != -1) {
                String imgPath = cursor.getString(idxImg);
                if (imgPath != null && !imgPath.isEmpty()) {
                    selectedImageUri = imgPath;
                    imgAvatar.setImageURI(Uri.parse(imgPath));
                }
            }
            cursor.close();
        }
    }

    private void openImagePicker() {
        Intent intent = new Intent();
        intent.setType("image/*");
        intent.setAction(Intent.ACTION_GET_CONTENT);
        startActivityForResult(Intent.createChooser(intent, "Select Picture"), PICK_IMAGE_REQUEST);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK && data != null && data.getData() != null) {
            Uri imageUri = data.getData();
            // Lưu ảnh vào bộ nhớ trong của app để dùng lâu dài
            String savedPath = saveImageToInternalStorage(imageUri);
            if(savedPath != null) {
                selectedImageUri = savedPath; // Lưu đường dẫn file
                imgAvatar.setImageURI(Uri.parse(savedPath)); // Hiển thị lên
            }
        }
    }

    // Hàm phụ trợ: Copy ảnh vào bộ nhớ app (để tránh mất quyền truy cập sau này)
    private String saveImageToInternalStorage(Uri uri) {
        try {
            InputStream inputStream = getContentResolver().openInputStream(uri);
            // Tạo file tên là profile_timestamp.jpg
            String fileName = "profile_" + System.currentTimeMillis() + ".jpg";
            File file = new File(getFilesDir(), fileName);
            OutputStream outputStream = new FileOutputStream(file);

            byte[] buffer = new byte[1024];
            int length;
            while ((length = inputStream.read(buffer)) > 0) {
                outputStream.write(buffer, 0, length);
            }
            outputStream.close();
            inputStream.close();
            return file.getAbsolutePath(); // Trả về đường dẫn tuyệt đối
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Failed to save image", Toast.LENGTH_SHORT).show();
            return null;
        }
    }
}