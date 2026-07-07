package com.example.qlysuckhoe;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.ImageButton;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.navigation.NavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.FirebaseDatabase;
import com.squareup.picasso.Picasso;

public class ProfileActivity extends AppCompatActivity {

    private ImageView imgProfileView;
    private TextView tvName, tvEmail, tvPhone, tvGender, tvBirthday;
    private Button btnEditProfile;
    private ImageButton btnBack;
    private NavigationView navigationView;
    private BottomNavigationView bottomNavigationView;

    private SharedPreferences sharedPreferences;
    private static final String PREF_NAME = "UserProfile";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profileu);

        imgProfileView = findViewById(R.id.imgProfileView);
        tvName = findViewById(R.id.tvName);
        tvEmail = findViewById(R.id.tvEmail);
        tvPhone = findViewById(R.id.tvPhone);
        tvGender = findViewById(R.id.tvGender);
        tvBirthday = findViewById(R.id.tvBirthday);
        navigationView = findViewById(R.id.navigation_view);
        btnEditProfile = findViewById(R.id.btnEditProfile);
        btnBack = findViewById(R.id.btnBack);
        bottomNavigationView = findViewById(R.id.bottom_navigation);

        sharedPreferences = getSharedPreferences(PREF_NAME, MODE_PRIVATE);

        // Load dữ liệu hồ sơ
        loadProfile();

        // Nút sửa hồ sơ
        btnEditProfile.setOnClickListener(v -> {
            startActivity(new Intent(ProfileActivity.this, EditProfileActivity.class));
        });

        // Nút quay lại
        btnBack.setOnClickListener(v -> {
            Intent intent = new Intent(ProfileActivity.this, MainActivity.class);
            startActivity(intent);
            finish();
        });

        // --- FIX CHỖ NÀY ---
        // Xử lý điều hướng dưới đáy
        bottomNavigationView.setSelectedItemId(R.id.nav_profile); // Đánh dấu đang ở Profile
        bottomNavigationView.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                startActivity(new Intent(ProfileActivity.this, MainActivity.class));
                finish();
                return true;
            } else if (id == R.id.nav_stats) {
                startActivity(new Intent(ProfileActivity.this, StatsActivity.class));
                finish();
                return true;
            } else if (id == R.id.nav_health) {
                startActivity(new Intent(ProfileActivity.this, HealthProfileListActivity.class));
                finish();
                return true;
            } else if (id == R.id.nav_profile) {
                // Đang ở đây rồi
                return true;
            }
            return false;
        });
        // --- HẾT PHẦN FIX ---
    }

    private void loadProfile() {
        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();

        FirebaseDatabase.getInstance().getReference("users")
                .child(uid)
                .get()
                .addOnSuccessListener(snapshot -> {
                    if (snapshot.exists()) {
                        String name = snapshot.child("name").getValue(String.class);
                        String email = snapshot.child("email").getValue(String.class);
                        String phone = snapshot.child("phone").getValue(String.class);
                        String gender = snapshot.child("gender").getValue(String.class);
                        String birthday = snapshot.child("birthday").getValue(String.class);
                        String photoUrl = snapshot.child("imageUrl").getValue(String.class);

                        tvName.setText(name != null ? name : "No Name");
                        tvEmail.setText(email != null ? email : "No Email");
                        tvPhone.setText(phone != null ? phone : "Đang load");
                        tvGender.setText(gender != null ? gender : "Chưa rõ");
                        tvBirthday.setText(birthday != null ? birthday : "Chưa cập nhật");

                        if (photoUrl != null && !photoUrl.isEmpty()) {
                            Picasso.get().load(photoUrl)
                                    .placeholder(R.drawable.ic_person)
                                    .into(imgProfileView);
                        } else {
                            imgProfileView.setImageResource(R.drawable.ic_person);
                        }
                    }
                });
    }
}
