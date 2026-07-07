package com.example.qlysuckhoe;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class EditActivity extends AppCompatActivity {

    private EditText edtTitle, edtActivityType, edtStartTime, edtDuration, edtIntensity,
            edtDistance, edtEnergy, edtSteps, edtNotes;
    private Button btnUpdate;

    private DatabaseReference dbRef;
    private String userID;
    private String activityId; // key của activity cần sửa

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit); // hoặc dùng lại layout thêm mới

        // Ánh xạ View
        edtTitle = findViewById(R.id.edtTitle);
        edtActivityType = findViewById(R.id.edtActivityType);
        edtStartTime = findViewById(R.id.edtStartTime);
        edtDuration = findViewById(R.id.edtDuration);
        edtIntensity = findViewById(R.id.edtIntensity);
        edtDistance = findViewById(R.id.edtDistance);
        edtEnergy = findViewById(R.id.edtEnergy);
        edtSteps = findViewById(R.id.edtSteps);
        edtNotes = findViewById(R.id.edtNotes);
        btnUpdate = findViewById(R.id.btnUpdate); // có thể dùng lại nút "Save" -> đổi text thành "Update"

        userID = FirebaseAuth.getInstance().getCurrentUser() != null ?
                FirebaseAuth.getInstance().getCurrentUser().getUid() : "defaultUser";

        // Lấy key từ Intent
        activityId = getIntent().getStringExtra("activityId");
        if (activityId == null || activityId.isEmpty()) {
            Toast.makeText(this, "Không tìm thấy hoạt động để sửa!", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        dbRef = FirebaseDatabase.getInstance()
                .getReference("activities")
                .child(userID)
                .child(activityId);

        // Load dữ liệu cũ từ Firebase
        loadActivityData();

        // Khi nhấn nút cập nhật
        btnUpdate.setOnClickListener(v -> updateActivity());
    }

    private void loadActivityData() {
        dbRef.get().addOnSuccessListener(snapshot -> {
            if (snapshot.exists()) {
                FullActivityModel model = snapshot.getValue(FullActivityModel.class);
                if (model != null) {
                    edtTitle.setText(model.getTitle());
                    edtActivityType.setText(model.getType());
                    edtStartTime.setText(model.getStart());
                    edtDuration.setText(model.getDuration());
                    edtIntensity.setText(model.getIntensity());
                    edtDistance.setText(model.getDistance());
                    edtEnergy.setText(model.getEnergy());
                    edtSteps.setText(model.getSteps());
                    edtNotes.setText(model.getNotes());
                }
            } else {
                Toast.makeText(this, "Không tìm thấy dữ liệu hoạt động!", Toast.LENGTH_SHORT).show();
            }
        }).addOnFailureListener(e ->
                Toast.makeText(this, "Lỗi tải dữ liệu: " + e.getMessage(), Toast.LENGTH_SHORT).show()
        );
    }

    private void updateActivity() {
        String title = edtTitle.getText().toString().trim();
        String type = edtActivityType.getText().toString().trim();
        String start = edtStartTime.getText().toString().trim();
        String duration = edtDuration.getText().toString().trim();
        String intensity = edtIntensity.getText().toString().trim();
        String distance = edtDistance.getText().toString().trim();
        String energy = edtEnergy.getText().toString().trim();
        String steps = edtSteps.getText().toString().trim();
        String notes = edtNotes.getText().toString().trim();

        if (TextUtils.isEmpty(title)) {
            Toast.makeText(this, "Please enter a title", Toast.LENGTH_SHORT).show();
            return;
        }

        String date = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(new Date());

        FullActivityModel updated = new FullActivityModel(
                title, type, start, duration, intensity, distance, energy, steps, notes, date
        );

        dbRef.setValue(updated)
                .addOnSuccessListener(unused -> {
                    Toast.makeText(this, "Cập nhật thành công!", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Cập nhật thất bại: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                );
    }
}
