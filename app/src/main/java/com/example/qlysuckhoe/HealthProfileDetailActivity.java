package com.example.qlysuckhoe;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

public class HealthProfileDetailActivity extends AppCompatActivity {

    private TextView tvName, tvAge, tvGender, tvHeight, tvWeight, tvBmi, tvNote;
    private Button btnEdit, btnDelete;
    private String profileId;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_health_profile_detail);

        tvName = findViewById(R.id.tvName);
        tvAge = findViewById(R.id.tvAge);
        tvGender = findViewById(R.id.tvGender);
        tvHeight = findViewById(R.id.tvHeight);
        tvWeight = findViewById(R.id.tvWeight);
        tvBmi = findViewById(R.id.tvBmi);
        tvNote = findViewById(R.id.tvNote);

        btnEdit = findViewById(R.id.btnEdit);
        btnDelete = findViewById(R.id.btnDelete);

        // lấy dữ liệu từ adapter
        Intent i = getIntent();
        profileId = i.getStringExtra("id");
        String name = i.getStringExtra("name");
        int age = i.getIntExtra("age", 0);
        String gender = i.getStringExtra("gender");
        double height = i.getDoubleExtra("height", 0);
        double weight = i.getDoubleExtra("weight", 0);
        double bmi = i.getDoubleExtra("bmi", 0);
        String note = i.getStringExtra("note");

        // hiển thị
        tvName.setText("Họ tên: " + name);
        tvAge.setText("Tuổi: " + age);
        tvGender.setText("Giới tính: " + gender);
        tvHeight.setText("Chiều cao: " + height + " cm");
        tvWeight.setText("Cân nặng: " + weight + " kg");
        tvBmi.setText("BMI: " + bmi);
        tvNote.setText("Ghi chú: " + note);

        // sửa
        btnEdit.setOnClickListener(v -> {
            Intent editIntent = new Intent(this, AddEditProfileActivity.class);
            editIntent.putExtra("profileId", profileId);
            startActivity(editIntent);
        });

        // xóa
        btnDelete.setOnClickListener(v -> {
            Toast.makeText(this, "Thực hiện xóa ở đây (dùng Firebase)", Toast.LENGTH_SHORT).show();
            // ở đây bạn có thể gọi DatabaseReference để xóa:
            // FirebaseDatabase.getInstance().getReference("HealthProfiles")
            //   .child(uid).child(profileId).removeValue();
        });
    }
}
