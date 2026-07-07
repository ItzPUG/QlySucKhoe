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

    public class ReminderActivity extends AppCompatActivity {

        private TimePicker timePicker;
        private Button btnSetReminder, btnCancelReminder;
        private EditText etMessage;
        private Spinner spinnerSnooze;
        private AlarmManager alarmManager;
        private PendingIntent pendingIntent;
        private String reminderId;
        private DatabaseReference ref;

        @Override
        protected void onCreate(Bundle savedInstanceState) {
            super.onCreate(savedInstanceState);
            setContentView(R.layout.activity_reminder);

            timePicker = findViewById(R.id.timePicker);
            btnSetReminder = findViewById(R.id.btnSetReminder);
            btnCancelReminder = findViewById(R.id.btnCancelReminder);
            etMessage = findViewById(R.id.etMessage);
            spinnerSnooze = findViewById(R.id.spinnerSnooze);
            ImageButton btnBack = findViewById(R.id.btnBack);

            alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);

            String userId = FirebaseAuth.getInstance().getCurrentUser().getUid();
            ref = FirebaseDatabase.getInstance().getReference("Reminders").child(userId);

            btnBack.setOnClickListener(v -> {
                startActivity(new Intent(ReminderActivity.this, MainActivity.class));
                finish();
            });

            btnSetReminder.setOnClickListener(v -> setReminder());
            btnCancelReminder.setOnClickListener(v -> cancelReminder());

            // Android 13+ cần quyền thông báo
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, 1);
            }
        }

        private void setReminder() {
            int hour = timePicker.getHour();
            int minute = timePicker.getMinute();
            String message = etMessage.getText().toString().trim();
            if (message.isEmpty())
                message = "Đừng quên chăm sóc sức khỏe của bạn hôm nay!";

            // Lấy lựa chọn báo lại
            int snoozeMinutes = 0;
            String snoozeOption = spinnerSnooze.getSelectedItem().toString();
            if (snoozeOption.contains("5")) snoozeMinutes = 5;
            else if (snoozeOption.contains("10")) snoozeMinutes = 10;
            else if (snoozeOption.contains("15")) snoozeMinutes = 15;

            // Kiểm tra quyền exact alarm
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (!alarmManager.canScheduleExactAlarms()) {
                    Intent intent = new Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM);
                    startActivity(intent);
                    Toast.makeText(this, "⚠️ Vui lòng cho phép đặt báo thức chính xác", Toast.LENGTH_LONG).show();
                    return;
                }
            }

            // Lưu vào Firebase
            reminderId = ref.push().getKey();
            if (reminderId == null) reminderId = String.valueOf(System.currentTimeMillis());

            Reminder reminder = new Reminder(reminderId, message, hour, minute);
            reminder.setEnabled(true);
            ref.child(reminderId).setValue(reminder);

            // Tạo Calendar cho giờ hẹn
            Calendar calendar = Calendar.getInstance();
            calendar.set(Calendar.HOUR_OF_DAY, hour);
            calendar.set(Calendar.MINUTE, minute);
            calendar.set(Calendar.SECOND, 0);
            if (calendar.before(Calendar.getInstance())) calendar.add(Calendar.DAY_OF_MONTH, 1);

            // Intent tới Receiver
            Intent intent = new Intent(this, ReminderReceiver.class);
            intent.setAction("com.example.qlysuckhoe.REMINDER_TRIGGERED");
            intent.putExtra("message", message);
            intent.putExtra("snooze_minutes", snoozeMinutes);

            pendingIntent = PendingIntent.getBroadcast(
                    this,
                    reminderId.hashCode(),
                    intent,
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
            );

            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    alarmManager.setExactAndAllowWhileIdle(
                            AlarmManager.RTC_WAKEUP,
                            calendar.getTimeInMillis(),
                            pendingIntent
                    );
                } else {
                    alarmManager.setExact(
                            AlarmManager.RTC_WAKEUP,
                            calendar.getTimeInMillis(),
                            pendingIntent
                    );
                }

                Toast.makeText(this,
                        "⏰ Đã đặt nhắc nhở lúc " + hour + ":" + String.format("%02d", minute) +
                                (snoozeMinutes > 0 ? " (báo lại sau " + snoozeMinutes + " phút)" : ""),
                        Toast.LENGTH_SHORT
                ).show();
            } catch (SecurityException e) {
                e.printStackTrace();
                Toast.makeText(this, "⚠️ Không thể đặt nhắc nhở. Cần quyền đặt báo thức chính xác.", Toast.LENGTH_LONG).show();
            }

            // Quay về
            Intent back = new Intent(ReminderActivity.this, ReminderListActivity.class);
            back.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(back);
            finish();
        }

        private void cancelReminder() {
            if (pendingIntent != null) {
                alarmManager.cancel(pendingIntent);
                Toast.makeText(this, "❌ Nhắc nhở đã tắt!", Toast.LENGTH_SHORT).show();
            }
        }
    }
