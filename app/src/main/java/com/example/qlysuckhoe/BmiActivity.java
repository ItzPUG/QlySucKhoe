package com.example.qlysuckhoe;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.*;

import java.util.*;

public class BmiActivity extends AppCompatActivity {

    private Spinner spinnerProfiles;
    private TextView tvWeight, tvHeight, tvBmiValue, tvBmiStatus, tvSuggestion;
    private ProgressBar bmiProgress;

    private DatabaseReference profilesRef;
    private String userId;

    private final List<String> profileNames = new ArrayList<>();
    private final List<String> profileIds = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bmi);

        // Ánh xạ view
        spinnerProfiles = findViewById(R.id.spinner_profiles);
        tvWeight = findViewById(R.id.tvWeight);
        tvHeight = findViewById(R.id.tvHeight);
        tvBmiValue = findViewById(R.id.tvBmiValue);
        tvBmiStatus = findViewById(R.id.tvBmiStatus);
        tvSuggestion = findViewById(R.id.tvSuggestion);
        bmiProgress = findViewById(R.id.bmiProgress);
        ImageButton btnBack = findViewById(R.id.btnBack);

        // Firebase
        userId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        profilesRef = FirebaseDatabase.getInstance().getReference("HealthProfiles").child(userId);

        loadProfiles();

        btnBack.setOnClickListener(v -> {
            Intent intent = new Intent(BmiActivity.this, MainActivity.class);
            startActivity(intent);
            finish(); // Đóng BMI activity
        });

        //Bottom nè
        BottomNavigationView bottomNavigationView = findViewById(R.id.bottom_navigation);

        // Đặt mục hiện tại là BMI nếu bạn có icon tương ứng
        bottomNavigationView.setSelectedItemId(R.id.nav_bmi);

        bottomNavigationView.setOnItemSelectedListener(item -> {
            int id = item.getItemId();

            if (id == R.id.nav_home) {
                startActivity(new Intent(BmiActivity.this, MainActivity.class));
                overridePendingTransition(0, 0);
                finish();
                return true;
            } else if (id == R.id.nav_stats) {
                startActivity(new Intent(BmiActivity.this, StatsActivity.class));
                overridePendingTransition(0, 0);
                finish();
                return true;
            } else if (id == R.id.nav_health) {
                startActivity(new Intent(BmiActivity.this, HealthProfileListActivity.class));
                overridePendingTransition(0, 0);
                finish();
                return true;
            } else if (id == R.id.nav_profile) {
                startActivity(new Intent(BmiActivity.this, ProfileActivity.class));
                overridePendingTransition(0, 0);
                finish();
                return true;
            }

            return false;
        });


        spinnerProfiles.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position >= 0 && position < profileIds.size()) {
                    String profileId = profileIds.get(position);
                    loadLatestHistory(profileId);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private void loadProfiles() {
        profilesRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                profileNames.clear();
                profileIds.clear();

                for (DataSnapshot snap : snapshot.getChildren()) {
                    HealthProfile p = snap.getValue(HealthProfile.class);
                    if (p != null && p.getFullName() != null) {
                        profileNames.add(p.getFullName());
                        profileIds.add(snap.getKey());
                    }
                }

                if (profileNames.isEmpty()) {
                    Toast.makeText(BmiActivity.this, "Chưa có hồ sơ nào", Toast.LENGTH_SHORT).show();
                    return;
                }

                ArrayAdapter<String> adapter = new ArrayAdapter<>(
                        BmiActivity.this,
                        android.R.layout.simple_spinner_dropdown_item,
                        profileNames
                );
                spinnerProfiles.setAdapter(adapter);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }

    private void loadLatestHistory(String profileId) {
        profilesRef.child(profileId).child("history")
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        double weight = 0, height = 0, bmi = 0;

                        if (snapshot.exists()) {
                            // Lấy ngày mới nhất
                            List<String> dates = new ArrayList<>();
                            for (DataSnapshot snap : snapshot.getChildren()) {
                                dates.add(snap.getKey());
                            }
                            Collections.sort(dates);
                            String latestDate = dates.get(dates.size() - 1);
                            DataSnapshot latest = snapshot.child(latestDate);

                            weight = getDouble(latest.child("weight").getValue());
                            height = getDouble(latest.child("height").getValue());
                            bmi = getDouble(latest.child("bmi").getValue());
                        } else {
                            // Nếu chưa có history
                            profilesRef.child(profileId).addListenerForSingleValueEvent(new ValueEventListener() {
                                @Override
                                public void onDataChange(@NonNull DataSnapshot snap2) {
                                    double weight = getDouble(snap2.child("weight").getValue());
                                    double height = getDouble(snap2.child("height").getValue());
                                    double bmi = weight / Math.pow(height / 100, 2);
                                    updateBmiUI(weight, height, bmi);
                                }

                                @Override
                                public void onCancelled(@NonNull DatabaseError error) {}
                            });
                            return;
                        }

                        updateBmiUI(weight, height, bmi);
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {}
                });
    }

    private void updateBmiUI(double weight, double height, double bmi) {
        tvWeight.setText(String.format(Locale.getDefault(), "%.1f", weight));
        tvHeight.setText(String.format(Locale.getDefault(), "%.0f", height));
        tvBmiValue.setText(String.format(Locale.getDefault(), "%.1f", bmi));
        bmiProgress.setProgress((int) bmi);

        String status, suggestion;
        int color;

        if (bmi < 18.5) {
            status = "Thiếu cân";
            suggestion = "Hãy tăng cường dinh dưỡng và ăn đủ bữa mỗi ngày.";
            color = Color.parseColor("#2196F3"); // xanh dương
        } else if (bmi < 25) {
            status = "Bình thường";
            suggestion = "Bạn đang ở mức lý tưởng, hãy duy trì thói quen sinh hoạt!";
            color = Color.parseColor("#4CAF50"); // xanh lá
        } else if (bmi < 30) {
            status = "Thừa cân";
            suggestion = "Hạn chế đồ ăn nhiều dầu mỡ và tăng cường tập thể dục nhé.";
            color = Color.parseColor("#FF9800"); // cam
        } else {
            status = "Béo phì";
            suggestion = "Cần chú ý giảm cân, ăn nhiều rau xanh và tập thể dục đều đặn.";
            color = Color.parseColor("#F44336"); // đỏ
        }

        tvBmiStatus.setText(status);
        tvBmiStatus.setTextColor(color);
        tvBmiValue.setTextColor(color);
        tvSuggestion.setText(suggestion);
    }

    private double getDouble(Object obj) {
        if (obj == null) return 0;
        if (obj instanceof Long) return ((Long) obj).doubleValue();
        if (obj instanceof Double) return (Double) obj;
        try {
            return Double.parseDouble(String.valueOf(obj));
        } catch (Exception e) {
            return 0;
        }
    }
}
