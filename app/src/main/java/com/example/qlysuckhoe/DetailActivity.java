package com.example.qlysuckhoe;

import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class DetailActivity extends AppCompatActivity {

    private TextView tvDetailActivityType, tvDetailStart, tvDetailDuration,
            tvDetailIntensity, tvDetailDistance, tvDetailEnergy,
            tvDetailSteps, tvDetailNote, tvDetailDate;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail_activity);

        // 🟢 Ánh xạ view
        tvDetailActivityType = findViewById(R.id.tvDetailType);
        tvDetailStart = findViewById(R.id.tvDetailStartTime);
        tvDetailDuration = findViewById(R.id.tvDetailDuration);
        tvDetailIntensity = findViewById(R.id.tvDetailIntensity);
        tvDetailDistance = findViewById(R.id.tvDetailDistance);
        tvDetailEnergy = findViewById(R.id.tvDetailEnergy);
        tvDetailSteps = findViewById(R.id.tvDetailSteps);
        tvDetailNote = findViewById(R.id.tvDetailNote);
        tvDetailDate = findViewById(R.id.tvDetailDate);

        // 🟢 Nhận dữ liệu từ Intent
        String activityType = getIntent().getStringExtra("activityType");
        String start = getIntent().getStringExtra("start");
        String duration = getIntent().getStringExtra("duration");
        String intensity = getIntent().getStringExtra("intensity");
        String distance = getIntent().getStringExtra("distance");
        String energy = getIntent().getStringExtra("energy");
        String steps = getIntent().getStringExtra("steps");
        String notes = getIntent().getStringExtra("notes");
        String date = getIntent().getStringExtra("date");

        // 🟢 Hiển thị dữ liệu
        tvDetailActivityType.setText("🏃 Hoạt động: " + (activityType != null ? activityType : "Không có"));
        tvDetailStart.setText("🕒 Bắt đầu: " + (start != null ? start : "Không có"));
        tvDetailDuration.setText("⏱ Thời gian: " + (duration != null ? duration : "Không có"));
        tvDetailIntensity.setText("💪 Cường độ: " + (intensity != null ? intensity : "Không có"));
        tvDetailDistance.setText("📏 Quãng đường: " + (distance != null ? distance : "Không có"));
        tvDetailEnergy.setText("🔥 Năng lượng tiêu hao: " + (energy != null ? energy : "Không có"));
        tvDetailSteps.setText("👣 Bước chân: " + (steps != null ? steps : "Không có"));
        tvDetailNote.setText("📝 Ghi chú: " + (notes != null ? notes : "Không có"));
        tvDetailDate.setText("📅 Ngày: " + (date != null ? date : "Không rõ"));
    }
}
