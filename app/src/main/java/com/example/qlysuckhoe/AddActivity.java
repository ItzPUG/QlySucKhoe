package com.example.qlysuckhoe;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class AddActivity extends AppCompatActivity {

    private EditText edtTitle, edtActivityType, edtStartTime, edtDuration, edtIntensity,
            edtDistance, edtEnergy, edtSteps, edtNotes;
    private Button btnSave;

    private DatabaseReference dbRef;
    private String userID;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_activity);

        edtTitle = findViewById(R.id.edtTitle);
        edtActivityType = findViewById(R.id.edtActivityType);
        edtStartTime = findViewById(R.id.edtStartTime);
        edtDuration = findViewById(R.id.edtDuration);
        edtIntensity = findViewById(R.id.edtIntensity);
        edtDistance = findViewById(R.id.edtDistance);
        edtEnergy = findViewById(R.id.edtEnergy);
        edtSteps = findViewById(R.id.edtSteps);
        edtNotes = findViewById(R.id.edtNotes);
        btnSave = findViewById(R.id.btnSave);

        userID = FirebaseAuth.getInstance().getCurrentUser() != null ?
                FirebaseAuth.getInstance().getCurrentUser().getUid() : "defaultUser";

        dbRef = FirebaseDatabase.getInstance().getReference("activities").child(userID);

        btnSave.setOnClickListener(v -> saveActivity());
    }

    private void saveActivity() {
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

        // Tạo đối tượng model
        FullActivityModel model = new FullActivityModel(
                title, type, start, duration, intensity, distance, energy, steps, notes, date
        );

        String key = dbRef.push().getKey();
        if (key != null) {
            dbRef.child(key).setValue(model)
                    .addOnSuccessListener(unused -> {
                        Toast.makeText(this, "Saved successfully!", Toast.LENGTH_SHORT).show();
                        finish();
                    })
                    .addOnFailureListener(e ->
                            Toast.makeText(this, "Save failed: " + e.getMessage(), Toast.LENGTH_SHORT).show());
        }
    }
}
