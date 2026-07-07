package com.example.qlysuckhoe;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.HashMap;
import java.util.Map;

public class RegisterActivity extends AppCompatActivity {

    private EditText edtName, edtEmailReg, edtPasswordReg;
    private Button btnRegister;
    private TextView tvLogin;

    private FirebaseAuth mAuth;
    private DatabaseReference usersRef;

    private static final String TAG = "RegisterActivity";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        findViews();
        initFirebase();
        setListeners();
    }

    private void findViews() {
        edtName = findViewById(R.id.edtName);
        edtEmailReg = findViewById(R.id.edtEmailReg);
        edtPasswordReg = findViewById(R.id.edtPasswordReg);
        btnRegister = findViewById(R.id.btnRegister);
        tvLogin = findViewById(R.id.tvLogin);
    }

    private void initFirebase() {
        mAuth = FirebaseAuth.getInstance();
        usersRef = FirebaseDatabase.getInstance().getReference("users");
    }

    private void setListeners() {

        // Khi bấm nút Đăng ký
        btnRegister.setOnClickListener(v -> {

            String name = edtName.getText().toString().trim();
            String email = edtEmailReg.getText().toString().trim();
            String pass = edtPasswordReg.getText().toString().trim();

            if (isValidate(name, email, pass)) {
                attemptRegister();   // thực hiện đăng ký
            } else {
                Toast.makeText(RegisterActivity.this,
                        "Vui lòng nhập đầy đủ và hợp lệ!",
                        Toast.LENGTH_SHORT).show();
            }
        });

        // Khi bấm vào "Đã có tài khoản? Đăng nhập"
        tvLogin.setOnClickListener(v -> {
            Intent intent = new Intent(RegisterActivity.this, LoginActivity.class);
            startActivity(intent);
            finish();
        });
    }



    private void attemptRegister() {
        String name = edtName.getText().toString().trim();
        String email = edtEmailReg.getText().toString().trim();
        String pass = edtPasswordReg.getText().toString().trim();

        if (!isValidate(name, email, pass)) return;

        Log.d(TAG, "Bắt đầu tạo tài khoản...");
        mAuth.createUserWithEmailAndPassword(email, pass)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        Log.d(TAG, "Tạo user thành công!");
                        FirebaseUser user = mAuth.getCurrentUser();
                        if (user == null) {
                            Log.e(TAG, "FirebaseUser null!");
                            Toast.makeText(this, "Lỗi: user null", Toast.LENGTH_LONG).show();
                            return;
                        }
                        String uid = user.getUid();

                        Map<String, Object> userMap = new HashMap<>();
                        userMap.put("name", name);
                        userMap.put("email", email);
                        userMap.put("height", 0);
                        userMap.put("weight", 0);
                        userMap.put("bmi", 0);

                        Log.d(TAG, "Lưu thông tin vào Realtime Database...");
                        usersRef.child(uid).setValue(userMap)
                                .addOnCompleteListener(saveTask -> {
                                    if (saveTask.isSuccessful()) {
                                        Log.d(TAG, "Lưu thông tin thành công!");
                                        Toast.makeText(this,
                                                "Đăng ký thành công! Hãy đăng nhập",
                                                Toast.LENGTH_SHORT).show();

                                        mAuth.signOut();
                                        // ✅ Gửi email về LoginActivity
                                        Intent intent = new Intent(this, LoginActivity.class);
                                        intent.putExtra("email", email);
                                        startActivity(intent);
                                        finish();
                                    } else {
                                        Log.e(TAG, "Lỗi khi lưu data: ", saveTask.getException());
                                        Toast.makeText(this,
                                                "Lỗi lưu dữ liệu: " + saveTask.getException(),
                                                Toast.LENGTH_LONG).show();
                                    }
                                });
                    } else {
                        Log.e(TAG, "Đăng ký thất bại: ", task.getException());
                        Toast.makeText(this,
                                "Đăng ký thất bại: " + task.getException().getMessage(),
                                Toast.LENGTH_LONG).show();
                    }
                });
    }

    private boolean isValidate(String name, String email, String pass) {
        if (TextUtils.isEmpty(name)) {
            edtName.setError("Nhập tên");
            return false;
        }
        if (TextUtils.isEmpty(email)) {
            edtEmailReg.setError("Nhập email");
            return false;
        }
        if (TextUtils.isEmpty(pass) || pass.length() < 6) {
            edtPasswordReg.setError("Mật khẩu >= 6 ký tự");
            return false;
        }
        return true;
    }
}
