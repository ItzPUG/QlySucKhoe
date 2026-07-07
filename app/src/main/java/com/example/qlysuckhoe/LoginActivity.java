package com.example.qlysuckhoe;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class LoginActivity extends AppCompatActivity {

    private TextInputEditText edtEmail, edtPassword;
    private Button btnLogin;
    private TextView tvRegister;
    private FirebaseAuth mAuth;
    private SharedPreferences sharedPreferences;
    private static final String PREF_NAME = "UserProfile";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        findViews();
        initFirebase();
        setListeners();

        // ✅ Nếu từ màn hình Register gửi email về thì tự điền sẵn
        if (getIntent().hasExtra("email")) {
            String email = getIntent().getStringExtra("email");
            edtEmail.setText(email);
            edtPassword.requestFocus();
        }
    }

    private void findViews() {
        edtEmail = findViewById(R.id.edtEmail);
        edtPassword = findViewById(R.id.edtPassword);
        btnLogin = findViewById(R.id.btnLogin);
        tvRegister = findViewById(R.id.tvRegister);
    }

    private void initFirebase() {
        mAuth = FirebaseAuth.getInstance();
        sharedPreferences = getSharedPreferences(PREF_NAME, MODE_PRIVATE);
    }

    private void setListeners() {
        btnLogin.setOnClickListener(v -> {
            if (isValidate()) {
                loginUser();
            } else {
                Toast.makeText(LoginActivity.this, "Email hoặc mật khẩu không hợp lệ",
                        Toast.LENGTH_SHORT).show();
            }
        });

        tvRegister.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
            startActivity(intent);
            finish();
        });
    }

    private boolean isValidate() {
        String email = edtEmail.getText().toString().trim();
        String pass = edtPassword.getText().toString().trim();
        if (email.isEmpty()) {
            edtEmail.setError("Vui lòng nhập email");
            return false;
        }
        if (pass.isEmpty()) {
            edtPassword.setError("Vui lòng nhập mật khẩu");
            return false;
        }
        if (pass.length() < 6) {
            edtPassword.setError("Mật khẩu tối thiểu 6 ký tự");
            return false;
        }
        return true;
    }

    private void loginUser() {
        String email = edtEmail.getText().toString().trim();
        String pass = edtPassword.getText().toString().trim();

        mAuth.signInWithEmailAndPassword(email, pass)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        FirebaseUser user = mAuth.getCurrentUser();
                        if (user != null) {
                            sharedPreferences.edit()
                                    .putString("email", user.getEmail())
                                    .putString("uid", user.getUid())
                                    .apply();
                        }

                        Toast.makeText(LoginActivity.this,
                                "Đăng nhập thành công", Toast.LENGTH_SHORT).show();

                        Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                        startActivity(intent);
                        finish();
                    } else {
                        String errorMessage = (task.getException() != null)
                                ? task.getException().getMessage()
                                : "Lỗi không xác định";
                        Toast.makeText(LoginActivity.this,
                                "Đăng nhập thất bại: " + errorMessage,
                                Toast.LENGTH_LONG).show();
                    }
                });
    }
}
