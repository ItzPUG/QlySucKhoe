package com.example.qlysuckhoe;

import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.EmailAuthProvider;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class ChangePasswordActivity extends AppCompatActivity {

    private TextInputEditText edtOldPassword, edtNewPassword, edtConfirmPassword;
    private MaterialButton btnChangePassword;
    private ImageButton btnBack;

    private FirebaseAuth mAuth;
    private FirebaseUser currentUser;

    private static final String TAG = "ChangePasswordActivity";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_change_password);

        findViews();
        initFirebase();
        setListeners();
    }

    private void findViews() {
        edtOldPassword = findViewById(R.id.edtOldPassword);
        edtNewPassword = findViewById(R.id.edtNewPassword);
        edtConfirmPassword = findViewById(R.id.edtConfirmPassword);
        btnChangePassword = findViewById(R.id.btnChangePassword);
        btnBack = findViewById(R.id.btnBack);
    }

    private void initFirebase() {
        mAuth = FirebaseAuth.getInstance();
        currentUser = mAuth.getCurrentUser();
    }

    private void setListeners() {

        btnBack.setOnClickListener(v -> finish());

        btnChangePassword.setOnClickListener(v -> {

            String oldPass = edtOldPassword.getText().toString().trim();
            String newPass = edtNewPassword.getText().toString().trim();
            String confirmPass = edtConfirmPassword.getText().toString().trim();

            if (isValidate(oldPass, newPass, confirmPass)) {
                changePassword(oldPass, newPass);
            }
        });
    }

    private boolean isValidate(String oldPass, String newPass, String confirmPass) {
        if (TextUtils.isEmpty(oldPass)) {
            edtOldPassword.setError("Nhập mật khẩu cũ");
            return false;
        }
        if (TextUtils.isEmpty(newPass) || newPass.length() < 6) {
            edtNewPassword.setError("Mật khẩu mới >= 6 ký tự");
            return false;
        }
        if (!newPass.equals(confirmPass)) {
            edtConfirmPassword.setError("Mật khẩu nhập lại không khớp");
            return false;
        }
        return true;
    }

    private void changePassword(String oldPass, String newPass) {

        if (currentUser == null || currentUser.getEmail() == null) {
            Toast.makeText(this, "Lỗi xác thực người dùng!", Toast.LENGTH_LONG).show();
            Log.e(TAG, "currentUser null hoặc email null");
            return;
        }

        Log.d(TAG, "Bắt đầu xác thực lại mật khẩu cũ...");

        AuthCredential credential =
                EmailAuthProvider.getCredential(currentUser.getEmail(), oldPass);

        currentUser.reauthenticate(credential)
                .addOnSuccessListener(aVoid -> {

                    Log.d(TAG, "Xác thực thành công! Bắt đầu đổi mật khẩu...");

                    currentUser.updatePassword(newPass)
                            .addOnSuccessListener(unused -> {
                                Log.d(TAG, "Đổi mật khẩu thành công!");
                                Toast.makeText(this,
                                        "Đổi mật khẩu thành công!",
                                        Toast.LENGTH_SHORT).show();
                                finish();
                            })
                            .addOnFailureListener(e -> {
                                Log.e(TAG, "Lỗi khi đổi mật khẩu: ", e);
                                Toast.makeText(this,
                                        "Lỗi đổi mật khẩu: " + e.getMessage(),
                                        Toast.LENGTH_LONG).show();
                            });

                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Mật khẩu cũ sai: ", e);
                    Toast.makeText(this,
                            "Mật khẩu cũ không chính xác!",
                            Toast.LENGTH_SHORT).show();
                });
    }
}
