package com.example.qlysuckhoe;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.*;

import java.util.ArrayList;
import java.util.List;

public class HealthProfileListActivity extends AppCompatActivity {

    private RecyclerView rvProfiles;
    private FloatingActionButton btnAddProfile;
    private HealthProfileAdapter adapter;
    private List<HealthProfile> list = new ArrayList<>();
    private DatabaseReference userProfilesRef;
    private FirebaseUser currentUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile_list);

        // Ánh xạ view
        rvProfiles = findViewById(R.id.rvProfiles);
        btnAddProfile = findViewById(R.id.btnAddProfile);
        ImageButton btnBack = findViewById(R.id.btnBack);

        // Nút Back
        btnBack.setOnClickListener(v -> {
            Intent intent = new Intent(HealthProfileListActivity.this, MainActivity.class);
            startActivity(intent);
            finish();
        });

        // Bottom Navigation
        BottomNavigationView bottomNavigationView = findViewById(R.id.bottom_navigation);
        bottomNavigationView.setSelectedItemId(R.id.nav_health); // ✅ Đánh dấu mục "Hồ sơ" đang được chọn

        bottomNavigationView.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                startActivity(new Intent(HealthProfileListActivity.this, MainActivity.class));
                return true;
            } else if (id == R.id.nav_stats) {
                startActivity(new Intent(HealthProfileListActivity.this, StatsActivity.class));
                return true;
            } else if (id == R.id.nav_health) {
                return true; // Đang ở trang này nên không cần làm gì
            } else if (id == R.id.nav_profile) {
                startActivity(new Intent(HealthProfileListActivity.this, ProfileActivity.class));
                return true;
            }
            return false;
        });


        // Kiểm tra đăng nhập Firebase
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

        // Adapter
        adapter = new HealthProfileAdapter(list, new HealthProfileAdapter.OnItemActionListener() {
            @Override
            public void onEdit(HealthProfile profile) {
                Intent it = new Intent(HealthProfileListActivity.this, AddEditProfileActivity.class);
                it.putExtra("profileId", profile.getId());
                startActivity(it);
            }

            @Override
            public void onDelete(HealthProfile profile) {
                userProfilesRef.child(profile.getId()).removeValue()
                        .addOnSuccessListener(aVoid ->
                                Toast.makeText(HealthProfileListActivity.this, "Đã xóa hồ sơ", Toast.LENGTH_SHORT).show())
                        .addOnFailureListener(e ->
                                Toast.makeText(HealthProfileListActivity.this, "Lỗi: " + e.getMessage(), Toast.LENGTH_SHORT).show());
            }
        });

        rvProfiles.setLayoutManager(new LinearLayoutManager(this));
        rvProfiles.setAdapter(adapter);

        // Xử lý Floating Button thêm hồ sơ
        btnAddProfile.setOnClickListener(v -> {
            Intent intent = new Intent(HealthProfileListActivity.this, AddEditProfileActivity.class);
            startActivity(intent);
        });

        // Tải dữ liệu hồ sơ
        loadProfiles();
    }

    private void loadProfiles() {
        userProfilesRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                list.clear();
                for (DataSnapshot child : snapshot.getChildren()) {
                    HealthProfile p = child.getValue(HealthProfile.class);
                    if (p != null) list.add(p);
                }
                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(HealthProfileListActivity.this,
                        "Lỗi tải dữ liệu: " + error.getMessage(),
                        Toast.LENGTH_SHORT).show();
            }
        });
    }
}
