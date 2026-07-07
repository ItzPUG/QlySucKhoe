package com.example.qlysuckhoe;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.squareup.picasso.Picasso;

import java.util.Calendar;
import java.util.HashMap;

public class EditProfileActivity extends AppCompatActivity {

    private EditText editName, editEmail, editPhone, editImageUrl, editBirthday;
    private ImageView profileImage;
    private Button btnSave;
    private RadioGroup radioGender;
    private RadioButton radioMale, radioFemale;
    private ImageButton btnBack;

    private SharedPreferences sharedPreferences;
    private static final String PREF_NAME = "UserProfile";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_profileu);

        // Ánh xạ view
        editName = findViewById(R.id.editName);
        editEmail = findViewById(R.id.editEmail);
        editPhone = findViewById(R.id.editPhone);
        editImageUrl = findViewById(R.id.editImageUrl);
        profileImage = findViewById(R.id.profileImage);
        btnSave = findViewById(R.id.btnSave);
        btnBack = findViewById(R.id.btnBack);

        radioGender = findViewById(R.id.radioGender);
        radioMale = findViewById(R.id.radioMale);
        radioFemale = findViewById(R.id.radioFemale);

        editBirthday = findViewById(R.id.editBirthday);

        sharedPreferences = getSharedPreferences(PREF_NAME, MODE_PRIVATE);

        // Load dữ liệu cũ
        loadProfile();

        // Hiển thị ảnh ngay khi nhập link
        editImageUrl.setOnFocusChangeListener((v, hasFocus) -> {
            if (!hasFocus) {
                String url = editImageUrl.getText().toString();
                if (!url.isEmpty()) {
                    Picasso.get().load(url).placeholder(R.drawable.ic_person).into(profileImage);
                }
            }
        });
        LinearLayout btnChangePassword = findViewById(R.id.btnChangePassword);

        btnChangePassword.setOnClickListener(v -> {
            Intent intent = new Intent(EditProfileActivity.this, ChangePasswordActivity.class);
            startActivity(intent);
        });

        // Xử lý back
        btnBack.setOnClickListener(v -> {
            // Quay về ProfileActivity
            Intent intent = new Intent(EditProfileActivity.this, ProfileActivity.class);
            startActivity(intent);
            finish(); // đóng EditProfileActivity
        });
        // Chọn ngày sinh bằng DatePicker
        editBirthday.setOnClickListener(v -> {
            final Calendar calendar = Calendar.getInstance();
            int year = calendar.get(Calendar.YEAR);
            int month = calendar.get(Calendar.MONTH);
            int day = calendar.get(Calendar.DAY_OF_MONTH);

            DatePickerDialog datePickerDialog = new DatePickerDialog(
                    EditProfileActivity.this,
                    (DatePicker view, int selectedYear, int selectedMonth, int selectedDay) -> {
                        String date = String.format("%02d/%02d/%04d", selectedDay, selectedMonth + 1, selectedYear);
                        editBirthday.setText(date);
                    },
                    year, month, day
            );
            datePickerDialog.show();
        });

        // Lưu dữ liệu
        btnSave.setOnClickListener(v -> {
            saveProfile();
            Toast.makeText(this, "Profile saved!", Toast.LENGTH_SHORT).show();
        });
    }

    private void loadProfile() {
        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();
        DatabaseReference ref = FirebaseDatabase.getInstance().getReference("users").child(uid);

        ref.get().addOnCompleteListener(task -> {
            if (task.isSuccessful() && task.getResult().exists()) {
                // Lấy dữ liệu từ Firebase
                String name = task.getResult().child("name").getValue(String.class);
                String email = task.getResult().child("email").getValue(String.class);
                String phone = task.getResult().child("phone").getValue(String.class);
                String imageUrl = task.getResult().child("imageUrl").getValue(String.class);
                String gender = task.getResult().child("gender").getValue(String.class);
                String birthday = task.getResult().child("birthday").getValue(String.class);

                // Gán dữ liệu vào UI
                editName.setText(name != null ? name : "");
                editEmail.setText(email != null ? email : "");
                editPhone.setText(phone != null ? phone : "");
                editImageUrl.setText(imageUrl != null ? imageUrl : "");
                editBirthday.setText(birthday != null ? birthday : "");

                if ("Nam".equals(gender)) {
                    radioMale.setChecked(true);
                } else if ("Nữ".equals(gender)) {
                    radioFemale.setChecked(true);
                }

                if (imageUrl != null && !imageUrl.isEmpty()) {
                    Picasso.get().load(imageUrl).placeholder(R.drawable.ic_person).into(profileImage);
                }

                // ✅ Lưu tạm vào SharedPreferences để ProfileActivity có thể dùng offline
                SharedPreferences.Editor editor = sharedPreferences.edit();
                editor.putString("name", name);
                editor.putString("email", email);
                editor.putString("phone", phone);
                editor.putString("imageUrl", imageUrl);
                editor.putString("gender", gender);
                editor.putString("birthday", birthday);
                editor.apply();

            } else {
                // Không có dữ liệu trên Firebase => hiển thị trống hoặc lấy từ SharedPreferences
                String name = sharedPreferences.getString("name", "");
                String email = sharedPreferences.getString("email", "");
                String phone = sharedPreferences.getString("phone", "");
                String imageUrl = sharedPreferences.getString("imageUrl", "");
                String gender = sharedPreferences.getString("gender", "");
                String birthday = sharedPreferences.getString("birthday", "");

                editName.setText(name);
                editEmail.setText(email);
                editPhone.setText(phone);
                editImageUrl.setText(imageUrl);
                editBirthday.setText(birthday);

                if (gender.equals("Nam")) radioMale.setChecked(true);
                if (gender.equals("Nữ")) radioFemale.setChecked(true);

                if (!imageUrl.isEmpty()) {
                    Picasso.get().load(imageUrl).placeholder(R.drawable.ic_person).into(profileImage);
                }
            }
        });
    }


    private void saveProfile() {
        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();
        DatabaseReference ref = FirebaseDatabase.getInstance().getReference("users").child(uid);

        // Lấy giới tính
        String gender = "";
        int selectedId = radioGender.getCheckedRadioButtonId();
        if (selectedId == R.id.radioMale) {
            gender = "Nam";
        } else if (selectedId == R.id.radioFemale) {
            gender = "Nữ";
        }

        // Đối tượng profile
        HashMap<String, Object> map = new HashMap<>();
        map.put("name", editName.getText().toString());
        map.put("email", editEmail.getText().toString());
        map.put("phone", editPhone.getText().toString());
        map.put("imageUrl", editImageUrl.getText().toString());
        map.put("gender", gender);
        map.put("birthday", editBirthday.getText().toString());

        // Lưu Firebase
        ref.updateChildren(map).addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                Toast.makeText(this, "Profile updated on Firebase!", Toast.LENGTH_SHORT).show();

                // Lưu local
                SharedPreferences.Editor editor = sharedPreferences.edit();
                for (String key : map.keySet()) {
                    editor.putString(key, map.get(key).toString());
                }
                editor.apply();

                // Quay về MainActivity
                Intent intent = new Intent(EditProfileActivity.this, MainActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);
                finish();
            } else {
                Toast.makeText(this, "Update failed: " + task.getException().getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
