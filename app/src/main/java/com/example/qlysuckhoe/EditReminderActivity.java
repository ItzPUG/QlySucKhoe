package com.example.qlysuckhoe;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;

public class EditReminderActivity extends AppCompatActivity {

    private TimePicker timePickerEdit;
    private EditText etMessageEdit;
    private Spinner spinnerSnoozeEdit;
    private Button btnSaveEdit;
    private ImageButton btnBack;

    private String reminderId;
    private DatabaseReference ref;
    private AlarmManager alarmManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_reminder);

        timePickerEdit = findViewById(R.id.timePickerEdit);
        etMessageEdit = findViewById(R.id.etMessageEdit);
        spinnerSnoozeEdit = findViewById(R.id.spinnerSnoozeEdit);
        btnSaveEdit = findViewById(R.id.btnSaveEdit);
        btnBack = findViewById(R.id.btnBack);

        alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);

        // safety: kiểm tra user null
        if (FirebaseAuth.getInstance().getCurrentUser() == null) {
            Toast.makeText(this, "Chưa đăng nhập", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        String userId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        ref = FirebaseDatabase.getInstance().getReference("Reminders").child(userId);

        // Lấy intent (ReminderListActivity đang gửi "id")
        reminderId = getIntent().getStringExtra("id");
        String message = getIntent().getStringExtra("message");
        int hour = getIntent().getIntExtra("hour", 0);
        int minute = getIntent().getIntExtra("minute", 0);
        int snooze = getIntent().getIntExtra("snooze", 0);

        etMessageEdit.setText(message);
        timePickerEdit.setHour(hour);
        timePickerEdit.setMinute(minute);

        // Chọn đúng item snooze theo giá trị nhận được từ Firebase
        String[] snoozeValues = getResources().getStringArray(R.array.snooze_options);

        for (int i = 0; i < snoozeValues.length; i++) {
            if (snoozeValues[i].startsWith(String.valueOf(snooze))) {
                spinnerSnoozeEdit.setSelection(i);
                break;
            }
        }


        btnSaveEdit.setOnClickListener(v -> saveChanges());
        // Xử lý back
        btnBack.setOnClickListener(v -> {
            Intent intent = new Intent(EditReminderActivity.this, ReminderListActivity.class);
            startActivity(intent);
            finish();
        });
    }

    private void saveChanges() {
        int newHour = timePickerEdit.getHour();
        int newMinute = timePickerEdit.getMinute();
        String newMessage = etMessageEdit.getText().toString();
        int newSnooze = getSnoozeMinutes();

        if (reminderId == null || reminderId.isEmpty()) {
            Toast.makeText(this, "Không xác định được nhắc nhở!", Toast.LENGTH_SHORT).show();
            return;
        }

        // *** Quan trọng: set Calendar theo giờ mới trước khi lưu "time" ***
        Calendar c = Calendar.getInstance();
        c.set(Calendar.HOUR_OF_DAY, newHour);
        c.set(Calendar.MINUTE, newMinute);
        c.set(Calendar.SECOND, 0);
        if (c.before(Calendar.getInstance())) c.add(Calendar.DAY_OF_MONTH, 1);

        Map<String, Object> updates = new HashMap<>();
        updates.put("hour", newHour);
        updates.put("minute", newMinute);
        updates.put("message", newMessage);
        updates.put("snooze", newSnooze);
        updates.put("time", c.getTimeInMillis()); // lưu đúng thời điểm báo thức

        ref.child(reminderId).updateChildren(updates)
                .addOnSuccessListener(aVoid -> {
                    cancelOldAlarm();
                    setNewAlarm(newMessage, newHour, newMinute, newSnooze);
                    Toast.makeText(this, "✔️ Đã cập nhật nhắc nhở", Toast.LENGTH_SHORT).show();

                    // Trả dữ liệu về ListActivity
                    Intent resultIntent = new Intent();
                    resultIntent.putExtra("reminderId", reminderId);
                    resultIntent.putExtra("message", newMessage);
                    resultIntent.putExtra("hour", newHour);
                    resultIntent.putExtra("minute", newMinute);
                    resultIntent.putExtra("snooze", newSnooze);
                    setResult(RESULT_OK, resultIntent);

                    finish();
                })
                .addOnFailureListener(e -> Toast.makeText(this, "❌ Cập nhật thất bại: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }

    private int getSnoozeMinutes() {
        Object sel = spinnerSnoozeEdit.getSelectedItem();
        if (sel == null) return 0;

        String s = sel.toString().trim(); // dạng "5 phút"
        try {
            return Integer.parseInt(s.split(" ")[0]); // lấy số đầu tiên
        } catch (Exception e) {
            return 0;
        }
    }


    private void cancelOldAlarm() {
        Intent intent = new Intent(this, ReminderReceiver.class);

        PendingIntent pi = PendingIntent.getBroadcast(
                this,
                reminderId.hashCode(), // same requestCode as when created
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        alarmManager.cancel(pi);
    }

    private void setNewAlarm(String message, int hour, int minute, int snooze) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (!alarmManager.canScheduleExactAlarms()) {
                Toast.makeText(this, "⚠️ Cần quyền đặt báo thức chính xác", Toast.LENGTH_LONG).show();
                Intent intent = new Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM);
                startActivity(intent);
                return;
            }
        }

        Calendar c = Calendar.getInstance();
        c.set(Calendar.HOUR_OF_DAY, hour);
        c.set(Calendar.MINUTE, minute);
        c.set(Calendar.SECOND, 0);
        if (c.before(Calendar.getInstance())) c.add(Calendar.DAY_OF_MONTH, 1);

        Intent intent = new Intent(this, ReminderReceiver.class);
        intent.putExtra("message", message);
        intent.putExtra("snooze_minutes", snooze);

        PendingIntent pi = PendingIntent.getBroadcast(
                this,
                reminderId.hashCode(),
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                alarmManager.setExactAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        c.getTimeInMillis(),
                        pi
                );
            } else {
                alarmManager.setExact(
                        AlarmManager.RTC_WAKEUP,
                        c.getTimeInMillis(),
                        pi
                );
            }
        } catch (SecurityException e) {
            Toast.makeText(this, "⚠️ Không thể đặt báo thức. Cần quyền exact alarm", Toast.LENGTH_LONG).show();
        }
    }
}
