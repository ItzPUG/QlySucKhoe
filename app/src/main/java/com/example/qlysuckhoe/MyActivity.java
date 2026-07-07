package com.example.qlysuckhoe;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.Toast;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.*;

import java.util.ArrayList;
import java.util.List;

public class MyActivity extends AppCompatActivity {

    private RecyclerView recyclerActivities;
    private Button btnAddActivity;
    private List<ActivityModel> activityList;
    private ActivityAdapter adapter;

    private DatabaseReference dbRef;
    private String userID;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_activity);

        recyclerActivities = findViewById(R.id.recyclerActivities);
        btnAddActivity = findViewById(R.id.btnAddActivity);

        recyclerActivities.setLayoutManager(new LinearLayoutManager(this));
        activityList = new ArrayList<>();
        adapter = new ActivityAdapter(MyActivity.this, activityList);
        recyclerActivities.setAdapter(adapter);

        userID = FirebaseAuth.getInstance().getCurrentUser() != null ?
                FirebaseAuth.getInstance().getCurrentUser().getUid() : "defaultUser";

        dbRef = FirebaseDatabase.getInstance().getReference("activities").child(userID);

        loadActivities();

        btnAddActivity.setOnClickListener(v ->
                startActivity(new Intent(MyActivity.this, AddActivity.class))
        );
        ImageButton btnBack = findViewById(R.id.btnBack);

        btnBack.setOnClickListener(v -> finish());
        BottomNavigationView bottomNavigationView = findViewById(R.id.bottom_navigation);
        bottomNavigationView.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                return true;
            } else if (id == R.id.nav_stats) {
                startActivity(new Intent(MyActivity.this, StatsActivity.class));
                return true;
            } else if (id == R.id.nav_health) {
                startActivity(new Intent(MyActivity.this, HealthProfileListActivity.class));
                return true;
            } else if (id == R.id.nav_profile) {
                startActivity(new Intent(MyActivity.this, ProfileActivity.class));
                return true;
            }
            return false;
        });
    }


    private ActivityModel selectedActivity = null; // 🔹 để lưu item được chọn

    private void loadActivities() {
        dbRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                activityList.clear();
                for (DataSnapshot data : snapshot.getChildren()) {
                    FullActivityModel full = data.getValue(FullActivityModel.class);
                    if (full != null) {
                        String key = data.getKey();
                        ActivityModel model = new ActivityModel(
                                full.getTitle(),
                                full.getActivityType(),   // ✅ lấy đúng loại hoạt động
                                full.getStartTime(),      // ✅ lấy thời gian bắt đầu
                                full.getDuration(),
                                full.getIntensity(),      // ✅ lấy cường độ
                                full.getDistance(),
                                full.getEnergy(),         // ✅ lấy năng lượng
                                full.getSteps(),          // ✅ lấy số bước
                                full.getNotes(),
                                full.getDate()
                        );
                        model.setKey(key);
                        activityList.add(model);
                    }
                }
                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(MyActivity.this, "Lỗi tải dữ liệu", Toast.LENGTH_SHORT).show();
            }
        });
    }


}
