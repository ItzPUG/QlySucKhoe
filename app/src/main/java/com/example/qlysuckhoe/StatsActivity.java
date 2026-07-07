package com.example.qlysuckhoe;

import android.content.Intent;
import android.os.Bundle;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;


import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.*;
import com.github.mikephil.charting.formatter.ValueFormatter;
import com.google.android.material.appbar.MaterialToolbar;
import android.graphics.Color;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.*;

import java.util.*;

public class StatsActivity extends AppCompatActivity {

    private Spinner spinnerProfiles, spinnerDates;
    private BarChart barChart;
    private TextView tvWeight, tvHeight, tvStatus, tvBmiValue, tvDate, tvNote;

    private DatabaseReference profilesRef;
    private String userId;
    private String selectedProfileId = null;
    private BottomNavigationView bottomNavigationView;
    private final List<String> profileIds = new ArrayList<>();
    private final List<String> profileNames = new ArrayList<>();
    private final List<String> availableDates = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_stats);

        spinnerProfiles = findViewById(R.id.spinner_profiles);
        spinnerDates = findViewById(R.id.spinner_dates);
        barChart = findViewById(R.id.barChart);
        tvWeight = findViewById(R.id.tvWeight);
        tvHeight = findViewById(R.id.tvHeight);
        tvStatus = findViewById(R.id.tvStatus);
        tvBmiValue = findViewById(R.id.tvBmiValue);
        tvDate = findViewById(R.id.tvDate);
        tvNote = findViewById(R.id.tvNote);

        userId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        profilesRef = FirebaseDatabase.getInstance().getReference("HealthProfiles").child(userId);

        loadProfiles();


        ImageButton btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> {
            Intent intent = new Intent(StatsActivity.this, MainActivity.class);
            startActivity(intent);
            finish(); // Đóng BMI activity
        });

        // --- Bottom Navigation ---
        BottomNavigationView bottomNavigationView = findViewById(R.id.bottomNavigation);
        bottomNavigationView.setSelectedItemId(R.id.nav_stats);

        bottomNavigationView.setOnItemSelectedListener(item -> {
            int id = item.getItemId();

            if (id == R.id.nav_home) {
                startActivity(new Intent(StatsActivity.this, MainActivity.class));
                overridePendingTransition(0, 0);
                finish();
                return true;
            } else if (id == R.id.nav_health) {
                startActivity(new Intent(StatsActivity.this, HealthProfileListActivity.class));
                overridePendingTransition(0, 0);
                finish();
                return true;
            } else if (id == R.id.nav_profile) {
                startActivity(new Intent(StatsActivity.this, ProfileActivity.class));
                overridePendingTransition(0, 0);
                finish();
                return true;
            } else if (id == R.id.nav_stats) {
                return true;
            }
            return false;
        });


        spinnerProfiles.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, android.view.View view, int pos, long id) {
                if (pos >= 0 && pos < profileIds.size()) {
                    selectedProfileId = profileIds.get(pos);
                    loadAvailableDates(selectedProfileId);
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
                    Toast.makeText(StatsActivity.this, "Chưa có hồ sơ nào", Toast.LENGTH_SHORT).show();
                    return;
                }

                ArrayAdapter<String> adapter = new ArrayAdapter<>(
                        StatsActivity.this,
                        android.R.layout.simple_spinner_item,
                        profileNames
                );
                adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                spinnerProfiles.setAdapter(adapter);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(StatsActivity.this, "Lỗi: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadAvailableDates(String profileId) {
        profilesRef.child(profileId).child("history")
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        availableDates.clear();
                        for (DataSnapshot snap : snapshot.getChildren()) {
                            availableDates.add(snap.getKey());
                        }

                        if (availableDates.isEmpty()) {
                            Toast.makeText(StatsActivity.this, "Không có lịch sử nào", Toast.LENGTH_SHORT).show();
                            spinnerDates.setAdapter(null);
                            return;
                        }

                        // Sắp xếp theo ngày tăng dần
                        Collections.sort(availableDates);

                        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                                StatsActivity.this,
                                android.R.layout.simple_spinner_item,
                                availableDates
                        );
                        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                        spinnerDates.setAdapter(adapter);

                        // Chọn mặc định là ngày mới nhất
                        spinnerDates.setSelection(availableDates.size() - 1);
                        loadProfileData(profileId, availableDates.get(availableDates.size() - 1));
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        Toast.makeText(StatsActivity.this, "Lỗi: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });

        spinnerDates.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, android.view.View view, int position, long id) {
                if (position >= 0 && position < availableDates.size()) {
                    String date = availableDates.get(position);
                    loadProfileData(profileId, date);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private void loadProfileData(String profileId, String selectedDate) {
        profilesRef.child(profileId)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        HealthProfile profile = snapshot.getValue(HealthProfile.class);
                        if (profile == null) return;

                        DataSnapshot historySnap = snapshot.child("history").child(selectedDate);
                        if (!historySnap.exists()) {
                            barChart.clear();
                            Toast.makeText(StatsActivity.this, "Không có dữ liệu cho ngày này", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        // --- Lấy dữ liệu ---
                        double weight = getDouble(historySnap.child("weight").getValue());
                        double height = getDouble(historySnap.child("height").getValue());
                        double bmi = getDouble(historySnap.child("bmi").getValue());

                        // Nếu chiều cao trong history không có, fallback từ profile gốc
                        if (height == 0)
                            height = getDouble(snapshot.child("height").getValue());

                        // --- Cập nhật giao diện ---
                        tvWeight.setText(String.format(Locale.getDefault(), "%.1f kg", weight));
                        tvHeight.setText(String.format(Locale.getDefault(), "Chiều cao: %.0f cm", height));
                        tvBmiValue.setText(String.format(Locale.getDefault(), "BMI: %.1f", bmi));
                        tvDate.setText(selectedDate);

                        // --- Cập nhật trạng thái BMI có màu sắc ---
                        String status;
                        int color;
                        if (bmi < 18.5) {
                            status = "Thiếu cân";
                            color = Color.parseColor("#2196F3");
                        } else if (bmi < 25) {
                            status = "Bình thường";
                            color = Color.parseColor("#4CAF50");
                        } else if (bmi < 30) {
                            status = "Thừa cân";
                            color = Color.parseColor("#FF9800");
                        } else {
                            status = "Béo phì";
                            color = Color.parseColor("#F44336");
                        }

                        tvStatus.setText(status);
                        tvStatus.setTextColor(color);
                        tvBmiValue.setTextColor(color);

                        // --- Vẽ biểu đồ ---
                        List<BarEntry> entries = new ArrayList<>();
                        entries.add(new BarEntry(0f, (float) weight));
                        entries.add(new BarEntry(1f, (float) (height / 10)));
                        entries.add(new BarEntry(2f, (float) bmi));

                        BarDataSet dataSet = new BarDataSet(entries, "Chỉ số trong ngày " + selectedDate);
                        dataSet.setColors(new int[]{
                                getResources().getColor(android.R.color.holo_green_light),
                                getResources().getColor(android.R.color.holo_blue_light),
                                getResources().getColor(android.R.color.holo_orange_light)
                        });
                        dataSet.setValueTextSize(14f);
                        dataSet.setValueTextColor(Color.BLACK);

                        BarData data = new BarData(dataSet);
                        data.setBarWidth(0.6f);

                        barChart.setData(data);
                        final String[] labels = {"Cân nặng", "Chiều cao (/10 cm)", "BMI"};
                        XAxis xAxis = barChart.getXAxis();
                        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
                        xAxis.setDrawGridLines(false);
                        xAxis.setGranularity(1f);
                        xAxis.setLabelCount(labels.length);
                        xAxis.setValueFormatter(new ValueFormatter() {
                            @Override
                            public String getFormattedValue(float value) {
                                int index = (int) value;
                                return (index >= 0 && index < labels.length) ? labels[index] : "";
                            }
                        });

                        barChart.getAxisRight().setEnabled(false);
                        barChart.getAxisLeft().setAxisMinimum(0f);
                        barChart.getDescription().setText("Thống kê ngày " + selectedDate);
                        barChart.getDescription().setTextSize(12f);
                        barChart.getDescription().setTextColor(Color.DKGRAY);
                        barChart.animateY(1000);
                        barChart.invalidate();
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        Toast.makeText(StatsActivity.this, "Lỗi: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }



    private double getDouble(Object obj) {
        if (obj instanceof Long) return ((Long) obj).doubleValue();
        if (obj instanceof Double) return (Double) obj;
        if (obj instanceof Integer) return ((Integer) obj).doubleValue();
        try {
            return Double.parseDouble(String.valueOf(obj));
        } catch (Exception e) {
            return 0;
        }
    }

    private String getBmiStatus(double bmi) {
        if (bmi < 18.5) return "Thiếu cân";
        else if (bmi < 25) return "Bình thường";
        else if (bmi < 30) return "Thừa cân";
        else return "Béo phì";
    }
}
