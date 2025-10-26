package com.example.btnhom.Activities;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.btnhom.Model.UserModel;
import com.example.btnhom.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class RegisterActivity extends AppCompatActivity {

    private EditText edtName, edtPhone, edtEmail, edtPassword, edtBirthdate; // Thêm edtBirthdate
    private TextView btnRegister;
    private ImageView ivBack;
    private FirebaseAuth mAuth;
    private DatabaseReference mDatabase;

    // Calendar để lưu lại ngày được chọn
    private final Calendar calendar = Calendar.getInstance();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        ivBack = findViewById(R.id.iv_back);
        ivBack.setOnClickListener(v -> onBackPressed());

        edtName = findViewById(R.id.edt_full_name);
        edtPhone = findViewById(R.id.edt_phone);
        edtEmail = findViewById(R.id.edt_email);
        edtPassword = findViewById(R.id.edt_pass);
        edtBirthdate = findViewById(R.id.edt_birthdate); // Khởi tạo edtBirthdate

        btnRegister = findViewById(R.id.tv_register);

        mAuth = FirebaseAuth.getInstance();
        mDatabase = FirebaseDatabase.getInstance().getReference("Users");

        // Thiết lập sự kiện click cho EditText ngày sinh để mở DatePickerDialog
        edtBirthdate.setOnClickListener(v -> showDatePickerDialog());

        btnRegister.setOnClickListener(v -> registerUser());
    }

    private void showDatePickerDialog() {
        // Khởi tạo DatePickerDialog với ngày hiện tại
        DatePickerDialog datePickerDialog = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    // Cập nhật Calendar với ngày được chọn
                    calendar.set(Calendar.YEAR, year);
                    calendar.set(Calendar.MONTH, month);
                    calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth);
                    // Định dạng ngày theo dd/MM/yyyy
                    SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
                    edtBirthdate.setText(sdf.format(calendar.getTime()));
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );
        datePickerDialog.show();
    }

    private void registerUser() {
        String name = edtName.getText().toString().trim();
        String phone = edtPhone.getText().toString().trim();
        String email = edtEmail.getText().toString().trim();
        String password = edtPassword.getText().toString().trim();
        String birthdate = edtBirthdate.getText().toString().trim(); // Lấy ngày sinh từ EditText

        if (name.isEmpty() || phone.isEmpty() || email.isEmpty() || password.isEmpty() || birthdate.isEmpty()) {
            Toast.makeText(this, "Vui lòng điền đầy đủ thông tin", Toast.LENGTH_SHORT).show();
            return;
        }

        mAuth.createUserWithEmailAndPassword(email, password).addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                String userId = mAuth.getCurrentUser().getUid();

                // Giả sử bạn sẽ thêm ảnh đại diện mặc định từ một URL cho người dùng mới
                String profileImageUrl = "https://your-default-image-url.com"; // Đổi URL này thành ảnh đại diện mặc định

                // Tạo đối tượng UserModel có bao gồm ngày sinh
                UserModel user = new UserModel(name, phone, email, profileImageUrl, birthdate);

                mDatabase.child(userId).setValue(user).addOnCompleteListener(task2 -> {
                    if (task2.isSuccessful()) {
                        Toast.makeText(this, "Đăng ký thành công", Toast.LENGTH_SHORT).show();
                        finish();
                    } else {
                        Toast.makeText(this, "Lỗi lưu dữ liệu: " + task2.getException(), Toast.LENGTH_SHORT).show();
                    }
                });
            } else {
                Toast.makeText(this, "Đăng ký thất bại: " + task.getException().getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
