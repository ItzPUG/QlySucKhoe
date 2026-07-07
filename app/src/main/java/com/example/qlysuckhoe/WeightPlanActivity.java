package com.example.qlysuckhoe;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.components.YAxis;
import com.github.mikephil.charting.data.*;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.*;

import java.util.*;

public class WeightPlanActivity extends AppCompatActivity {

    private Spinner spinnerProfiles;
    private LineChart lineChart;
    private TextView tvMilestones;

    private DatabaseReference profilesRef;
    private String userId;
    private final List<String> profileIds = new ArrayList<>();
    private final List<String> profileNames = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_weight_plan);

        spinnerProfiles = findViewById(R.id.spinner_profiles);
        lineChart = findViewById(R.id.weightChart);
        tvMilestones = findViewById(R.id.tvMilestones);

        userId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        profilesRef = FirebaseDatabase.getInstance().getReference("HealthProfiles").child(userId);

        loadProfiles();

        // Nút quay lại
        ImageButton btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> {
            startActivity(new Intent(this, MainActivity.class));
            finish();
        });

        // --- Bottom Navigation ---
        BottomNavigationView bottomNavigationView = findViewById(R.id.bottomNavigation);
        bottomNavigationView.setSelectedItemId(R.id.nav_stats);

        bottomNavigationView.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                startActivity(new Intent(this, MainActivity.class));
                overridePendingTransition(0, 0);
                finish();
                return true;
            } else if (id == R.id.nav_health) {
                startActivity(new Intent(this, HealthProfileListActivity.class));
                overridePendingTransition(0, 0);
                finish();
                return true;
            } else if (id == R.id.nav_profile) {
                startActivity(new Intent(this, ProfileActivity.class));
                overridePendingTransition(0, 0);
                finish();
                return true;
            } else if (id == R.id.nav_stats) {
                return true;
            }
            return false;
        });

        // Khi chọn hồ sơ
        spinnerProfiles.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, android.view.View view, int pos, long id) {
                if (pos >= 0 && pos < profileIds.size()) {
                    String selectedId = profileIds.get(pos);
                    loadWeightPlan(selectedId);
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
                profileIds.clear();
                profileNames.clear();

                for (DataSnapshot snap : snapshot.getChildren()) {
                    HealthProfile p = snap.getValue(HealthProfile.class);
                    if (p != null && p.getFullName() != null) {
                        profileIds.add(snap.getKey());
                        profileNames.add(p.getFullName());
                    }
                }

                if (profileIds.isEmpty()) {
                    Toast.makeText(WeightPlanActivity.this, "Chưa có hồ sơ nào", Toast.LENGTH_SHORT).show();
                    return;
                }

                ArrayAdapter<String> adapter = new ArrayAdapter<>(
                        WeightPlanActivity.this,
                        android.R.layout.simple_spinner_item,
                        profileNames
                );
                adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                spinnerProfiles.setAdapter(adapter);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(WeightPlanActivity.this, "Lỗi: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadWeightPlan(String profileId) {
        // Lấy dữ liệu weight từ Firebase (ví dụ có thể dựa vào "history")
        profilesRef.child(profileId).child("history")
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        List<Entry> entries = new ArrayList<>();
                        List<String> labels = new ArrayList<>();
                        int index = 0;

                        for (DataSnapshot snap : snapshot.getChildren()) {
                            Double weight = getDoubleValue(snap.child("weight").getValue());
                            if (weight != null && weight > 0) {
                                entries.add(new Entry(index, weight.floatValue()));
                                labels.add(snap.getKey());
                                index++;
                            }
                        }

                        if (entries.isEmpty()) {
                            Toast.makeText(WeightPlanActivity.this, "Không có dữ liệu cân nặng", Toast.LENGTH_SHORT).show();
                            lineChart.clear();
                            return;
                        }

                        // --- Vẽ biểu đồ ---
                        LineDataSet dataSet = new LineDataSet(entries, "Weight Progress");
                        dataSet.setMode(LineDataSet.Mode.CUBIC_BEZIER);
                        dataSet.setColor(Color.parseColor("#FF9800"));
                        dataSet.setLineWidth(3f);
                        dataSet.setCircleColor(Color.parseColor("#3F51B5"));
                        dataSet.setCircleRadius(5f);
                        dataSet.setValueTextSize(12f);
                        dataSet.setDrawFilled(true);
                        dataSet.setFillAlpha(100);
                        dataSet.setFillColor(Color.parseColor("#FFE0B2"));
                        dataSet.setDrawValues(false);

                        LineData lineData = new LineData(dataSet);
                        lineChart.setData(lineData);
                        lineChart.getDescription().setEnabled(false);
                        lineChart.getLegend().setEnabled(false);
                        lineChart.getAxisRight().setEnabled(false);
                        lineChart.setDrawGridBackground(false);
                        lineChart.animateY(1000);

                        // --- Trục X ---
                        XAxis xAxis = lineChart.getXAxis();
                        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
                        xAxis.setValueFormatter(new IndexAxisValueFormatter(labels));
                        xAxis.setTextColor(Color.DKGRAY);
                        xAxis.setGranularity(1f);
                        xAxis.setDrawGridLines(false);

                        // --- Trục Y ---
                        YAxis yAxis = lineChart.getAxisLeft();
                        yAxis.setTextColor(Color.DKGRAY);
                        yAxis.setGranularity(1f);
                        yAxis.setAxisMinimum(0);

                        lineChart.invalidate();

                        // --- Milestones ---
                        StringBuilder milestones = new StringBuilder("\n");
                        for (int i = 0; i < entries.size(); i++) {
                            milestones.append(String.format("• %.1f kg by %s\n", entries.get(i).getY(), labels.get(i)));
                        }
                        tvMilestones.setText(milestones.toString());
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        Toast.makeText(WeightPlanActivity.this, "Lỗi: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private Double getDoubleValue(Object val) {
        try {
            return Double.parseDouble(String.valueOf(val));
        } catch (Exception e) {
            return null;
        }
    }
}
