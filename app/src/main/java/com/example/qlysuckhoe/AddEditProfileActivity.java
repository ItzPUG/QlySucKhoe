package com.example.qlysuckhoe;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.*;
import java.text.SimpleDateFormat;
import java.util.*;

public class AddEditProfileActivity extends AppCompatActivity {

    private EditText etFullName, etBirthDate, etAge, etHeight, etWeight,
            etBloodPressure, etHeartRate, etPhone, etNote;
    private RadioGroup rgGender;
    private TextView tvBmi;
    private Button btnSave;
    private DatabaseReference userProfilesRef;
    private FirebaseUser currentUser;

    private String editProfileId = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_profile);

        // Ánh xạ View
        etFullName = findViewById(R.id.etFullName);
        etBirthDate = findViewById(R.id.etBirthDate);
        etAge = findViewById(R.id.etAge);
        rgGender = findViewById(R.id.rgGender);
        etHeight = findViewById(R.id.etHeight);
        etWeight = findViewById(R.id.etWeight);
        etBloodPressure = findViewById(R.id.etBloodPressure);
        etHeartRate = findViewById(R.id.etHeartRate);
        etPhone = findViewById(R.id.etPhone);
        etNote = findViewById(R.id.etNote);
        tvBmi = findViewById(R.id.tvBmi);
        btnSave = findViewById(R.id.btnSaveProfile);

        // Lấy user hiện tại
        currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser == null) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        String uid = currentUser.getUid();
        userProfilesRef = FirebaseDatabase.getInstance()
                .getReference("HealthProfiles")
                .child(uid);

        // Nếu là sửa hồ sơ
        if (getIntent() != null && getIntent().hasExtra("profileId")) {
            editProfileId = getIntent().getStringExtra("profileId");
            loadProfileForEdit(editProfileId);
            setTitle("Sửa hồ sơ");
        } else {
            setTitle("Thêm hồ sơ");
        }

        etBirthDate.setFocusable(false);
        etBirthDate.setOnClickListener(v -> showDatePickerDialog());

        // Tự động tính BMI khi rời khỏi height/weight
        View.OnFocusChangeListener bmiListener = (v, hasFocus) -> {
            if (!hasFocus) updateBmiDisplay();
        };
        etHeight.setOnFocusChangeListener(bmiListener);
        etWeight.setOnFocusChangeListener(bmiListener);

        btnSave.setOnClickListener(v -> saveProfile());
    }

    private void showDatePickerDialog() {
        final Calendar c = Calendar.getInstance();
        int year = c.get(Calendar.YEAR);
        int month = c.get(Calendar.MONTH);
        int day = c.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog dialog = new DatePickerDialog(
                this,
                (view, y, m, d) -> etBirthDate.setText(String.format(Locale.getDefault(),
                        "%02d/%02d/%04d", d, (m + 1), y)),
                year, month, day
        );
        dialog.show();
    }

    private void updateBmiDisplay() {
        String hs = etHeight.getText().toString().trim();
        String ws = etWeight.getText().toString().trim();
        if (!hs.isEmpty() && !ws.isEmpty()) {
            try {
                double h = Double.parseDouble(hs);
                double w = Double.parseDouble(ws);
                if (h > 0) {
                    double bmi = Math.round((w / ((h / 100.0) * (h / 100.0))) * 10.0) / 10.0;
                    tvBmi.setText(String.format(Locale.getDefault(), "BMI: %.1f", bmi));
                    updateBmiColor(bmi);
                }
            } catch (NumberFormatException ignored) {}
        }
    }

    private void updateBmiColor(double bmi) {
        if (bmi < 18.5)
            tvBmi.setTextColor(Color.BLUE);
        else if (bmi < 25)
            tvBmi.setTextColor(Color.parseColor("#10B981")); // xanh lá
        else if (bmi < 30)
            tvBmi.setTextColor(Color.parseColor("#F59E0B")); // cam
        else
            tvBmi.setTextColor(Color.RED);
    }

    private void loadProfileForEdit(String profileId) {
        userProfilesRef.child(profileId).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snap) {
                if (snap.exists()) {
                    HealthProfile p = snap.getValue(HealthProfile.class);
                    if (p != null) {
                        etFullName.setText(p.getFullName());
                        etBirthDate.setText(p.getBirthDate());
                        etAge.setText(String.valueOf(p.getAge()));
                        etHeight.setText(String.valueOf(p.getHeight()));
                        etWeight.setText(String.valueOf(p.getWeight()));
                        etBloodPressure.setText(p.getBloodPressure());
                        etHeartRate.setText(String.valueOf(p.getHeartRate()));
                        etPhone.setText(p.getPhone());
                        etNote.setText(p.getNote());
                        tvBmi.setText("BMI: " + p.getBmi());
                        updateBmiColor(p.getBmi());

                        if ("Nam".equalsIgnoreCase(p.getGender()))
                            rgGender.check(R.id.rbMale);
                        else if ("Nữ".equalsIgnoreCase(p.getGender()))
                            rgGender.check(R.id.rbFemale);
                        else
                            rgGender.check(R.id.rbOther);
                    }
                }
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }

    private void saveProfile() {
        String name = etFullName.getText().toString().trim();
        String birthDate = etBirthDate.getText().toString().trim();
        String ageStr = etAge.getText().toString().trim();
        String heightStr = etHeight.getText().toString().trim();
        String weightStr = etWeight.getText().toString().trim();
        String bloodPressure = etBloodPressure.getText().toString().trim();
        String heartRateStr = etHeartRate.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();
        String note = etNote.getText().toString().trim();

        if (TextUtils.isEmpty(name) || TextUtils.isEmpty(ageStr)
                || TextUtils.isEmpty(heightStr) || TextUtils.isEmpty(weightStr)) {
            Toast.makeText(this, "Vui lòng điền đầy đủ thông tin bắt buộc", Toast.LENGTH_SHORT).show();
            return;
        }

        int age, heartRate = 0;
        double height, weight;
        try {
            age = Integer.parseInt(ageStr);
            height = Double.parseDouble(heightStr);
            weight = Double.parseDouble(weightStr);
            if (!TextUtils.isEmpty(heartRateStr))
                heartRate = Integer.parseInt(heartRateStr);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Giá trị số không hợp lệ", Toast.LENGTH_SHORT).show();
            return;
        }

        String gender = "Khác";
        int checked = rgGender.getCheckedRadioButtonId();
        if (checked == R.id.rbMale) gender = "Nam";
        else if (checked == R.id.rbFemale) gender = "Nữ";

        String uid = currentUser.getUid();
        final String profileId = (editProfileId == null)
                ? userProfilesRef.push().getKey()
                : editProfileId;

        if (profileId == null) {
            Toast.makeText(this, "Lỗi tạo ID hồ sơ", Toast.LENGTH_SHORT).show();
            return;
        }

        double bmi = Math.round((weight / ((height / 100.0) * (height / 100.0))) * 10.0) / 10.0;

        String currentDate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
        final double finalHeight = height;
        final double finalWeight = weight;
        final double finalBmi = bmi;
        final int finalHeartRate = heartRate;
        final String finalNote = note;
        final String finalBloodPressure = bloodPressure;

        // 🔹 Tạo map chỉ chứa thông tin hồ sơ chính (không ghi đè history)
        Map<String, Object> profileUpdate = new HashMap<>();
        profileUpdate.put("id", profileId);
        profileUpdate.put("userId", uid);
        profileUpdate.put("fullName", name);
        profileUpdate.put("birthDate", birthDate);
        profileUpdate.put("age", age);
        profileUpdate.put("gender", gender);
        profileUpdate.put("height", height);
        profileUpdate.put("weight", weight);
        profileUpdate.put("bloodPressure", bloodPressure);
        profileUpdate.put("heartRate", heartRate);
        profileUpdate.put("phone", phone);
        profileUpdate.put("note", note);
        profileUpdate.put("bmi", bmi);

        // 🔹 Chỉ update, không ghi đè toàn bộ node
        userProfilesRef.child(profileId).updateChildren(profileUpdate)
                .addOnSuccessListener(aVoid -> {
                    DatabaseReference historyRef = userProfilesRef.child(profileId).child("history");

                    historyRef.addListenerForSingleValueEvent(new ValueEventListener() {
                        @Override
                        public void onDataChange(@NonNull DataSnapshot snapshot) {
                            Map<String, Object> historyEntry = new HashMap<>();
                            historyEntry.put("weight", finalWeight);
                            historyEntry.put("height", finalHeight);
                            historyEntry.put("bmi", finalBmi);
                            historyEntry.put("note", finalNote);
                            historyEntry.put("bloodPressure", finalBloodPressure);
                            historyEntry.put("heartRate", finalHeartRate);
                            historyEntry.put("userId", uid);

                            if (snapshot.hasChild(currentDate)) {
                                // 🔁 Nếu cùng ngày → cập nhật
                                historyRef.child(currentDate).updateChildren(historyEntry)
                                        .addOnSuccessListener(unused -> {
                                            Toast.makeText(AddEditProfileActivity.this,
                                                    "Đã cập nhật lịch sử ngày " + currentDate,
                                                    Toast.LENGTH_SHORT).show();
                                            finish();
                                        })
                                        .addOnFailureListener(e ->
                                                Toast.makeText(AddEditProfileActivity.this,
                                                        "Lỗi cập nhật lịch sử: " + e.getMessage(),
                                                        Toast.LENGTH_SHORT).show());
                            } else {
                                // 🆕 Nếu khác ngày → thêm mới
                                historyRef.child(currentDate).setValue(historyEntry)
                                        .addOnSuccessListener(unused -> {
                                            Toast.makeText(AddEditProfileActivity.this,
                                                    (editProfileId == null
                                                            ? "Thêm hồ sơ thành công"
                                                            : "Cập nhật thành công, thêm lịch sử ngày " + currentDate),
                                                    Toast.LENGTH_SHORT).show();
                                            finish();
                                        })
                                        .addOnFailureListener(e ->
                                                Toast.makeText(AddEditProfileActivity.this,
                                                        "Lỗi khi lưu lịch sử: " + e.getMessage(),
                                                        Toast.LENGTH_SHORT).show());
                            }
                        }

                        @Override
                        public void onCancelled(@NonNull DatabaseError error) {
                            Toast.makeText(AddEditProfileActivity.this,
                                    "Lỗi đọc dữ liệu lịch sử: " + error.getMessage(),
                                    Toast.LENGTH_SHORT).show();
                        }
                    });
                })
                .addOnFailureListener(e ->
                        Toast.makeText(AddEditProfileActivity.this,
                                "Lỗi lưu hồ sơ: " + e.getMessage(),
                                Toast.LENGTH_SHORT).show());
    }
}
