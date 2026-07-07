package com.example.qlysuckhoe;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.*;

import java.util.*;

public class ReminderListActivity extends AppCompatActivity {

    private ListView listView;
    private ReminderAdapter adapter;
    private List<Reminder> reminders = new ArrayList<>();
    private DatabaseReference ref;
    private String userId;
    private AlarmManager alarmManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reminder_list);

        listView = findViewById(R.id.listViewReminders);
        ImageButton btnBack = findViewById(R.id.btnBack);
        userId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        ref = FirebaseDatabase.getInstance().getReference("Reminders").child(userId);
        alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);

        adapter = new ReminderAdapter(this, reminders);
        listView.setAdapter(adapter);

        loadReminders();

        btnBack.setOnClickListener(v -> {
            startActivity(new Intent(ReminderListActivity.this, MainActivity.class));
            finish();
        });

        // ❌ Bỏ chức năng nhấn giữ để xóa
        // listView.setOnItemLongClickListener(null);

        listView.setOnItemClickListener((parent, view, position, id) -> {
            Reminder r = reminders.get(position);
            Intent i = new Intent(ReminderListActivity.this, EditReminderActivity.class);
            i.putExtra("id", r.getId());
            i.putExtra("message", r.getMessage());
            i.putExtra("hour", r.getHour());
            i.putExtra("minute", r.getMinute());
            i.putExtra("snooze", r.getSnooze());
            startActivityForResult(i, 101);
        });

        BottomNavigationView bottomNavigationView = findViewById(R.id.bottom_navigation);
        bottomNavigationView.setSelectedItemId(R.id.nav_reminder);
        bottomNavigationView.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                startActivity(new Intent(this, MainActivity.class));
                overridePendingTransition(0, 0);
                return true;
            } else if (id == R.id.nav_stats) {
                startActivity(new Intent(this, StatsActivity.class));
                overridePendingTransition(0, 0);
                return true;
            } else if (id == R.id.nav_health) {
                startActivity(new Intent(this, HealthProfileListActivity.class));
                overridePendingTransition(0, 0);
                return true;
            } else if (id == R.id.nav_profile) {
                startActivity(new Intent(this, ProfileActivity.class));
                overridePendingTransition(0, 0);
                return true;
            } else if (id == R.id.nav_reminder) {
                return true;
            }
            return false;
        });
    }

    private void loadReminders() {
        ref.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                reminders.clear();
                for (DataSnapshot snap : snapshot.getChildren()) {
                    Reminder r = snap.getValue(Reminder.class);
                    if (r != null) reminders.add(r);
                }
                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }

    // ==========================
    //  Dialog xác nhận xóa
    // ==========================
    private void showDeleteDialog(Reminder r) {
        new AlertDialog.Builder(this)
                .setTitle("Xác nhận xóa")
                .setMessage("Bạn có chắc muốn xóa nhắc nhở này?\n\n• " + r.getMessage())
                .setPositiveButton("Xóa", (dialog, id) -> removeReminderConfirmed(r))
                .setNegativeButton("Hủy", (dialog, id) -> dialog.dismiss())
                .show();
    }

    // Xóa thật sự sau khi xác nhận
    private void removeReminderConfirmed(Reminder r) {
        cancelReminder(r);
        ref.child(r.getId()).removeValue();
        reminders.remove(r);
        adapter.notifyDataSetChanged();
        Toast.makeText(this, "❌ Đã xóa: " + r.getMessage(), Toast.LENGTH_SHORT).show();
    }

    private void cancelReminder(Reminder r) {
        Intent intent = new Intent(this, ReminderReceiver.class);
        intent.setAction("com.example.qlysuckhoe.REMINDER_TRIGGERED");

        PendingIntent mainAlarm = PendingIntent.getBroadcast(
                this, r.getId().hashCode(), intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );
        alarmManager.cancel(mainAlarm);
    }

    private void setReminder(Reminder r) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (!alarmManager.canScheduleExactAlarms()) {
                Toast.makeText(this, "Ứng dụng cần quyền đặt báo thức chính xác.", Toast.LENGTH_LONG).show();
                Intent intent = new Intent(android.provider.Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM);
                intent.setData(android.net.Uri.parse("package:" + getPackageName()));
                startActivity(intent);
                return;
            }
        }

        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.HOUR_OF_DAY, r.getHour());
        calendar.set(Calendar.MINUTE, r.getMinute());
        calendar.set(Calendar.SECOND, 0);
        if (calendar.before(Calendar.getInstance())) calendar.add(Calendar.DAY_OF_MONTH, 1);

        Intent intent = new Intent(this, ReminderReceiver.class);
        intent.setAction("com.example.qlysuckhoe.REMINDER_TRIGGERED");
        intent.putExtra("message", r.getMessage());

        PendingIntent pi = PendingIntent.getBroadcast(
                this, r.getId().hashCode(),
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                alarmManager.setExactAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        calendar.getTimeInMillis(),
                        pi
                );
            } else {
                alarmManager.setExact(
                        AlarmManager.RTC_WAKEUP,
                        calendar.getTimeInMillis(),
                        pi
                );
            }
        } catch (SecurityException e) {
            Toast.makeText(this, "Thiếu quyền đặt báo thức chính xác.", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 101 && resultCode == RESULT_OK && data != null) {
            String id = data.getStringExtra("reminderId");
            String message = data.getStringExtra("message");
            int hour = data.getIntExtra("hour", 0);
            int minute = data.getIntExtra("minute", 0);
            int snooze = data.getIntExtra("snooze", 0);

            for (Reminder r : reminders) {
                if (r.getId().equals(id)) {
                    r.setMessage(message);
                    r.setHour(hour);
                    r.setMinute(minute);
                    r.setSnooze(snooze);
                    setReminder(r);
                    break;
                }
            }
            adapter.notifyDataSetChanged();
        }
    }

    // ==========================
    //  Adapter
    // ==========================
    private class ReminderAdapter extends ArrayAdapter<Reminder> {
        private Context context;
        private List<Reminder> reminderList;

        public ReminderAdapter(Context context, List<Reminder> reminders) {
            super(context, 0, reminders);
            this.context = context;
            this.reminderList = reminders;
        }

        @NonNull
        @Override
        public android.view.View getView(int position, android.view.View convertView, @NonNull android.view.ViewGroup parent) {
            if (convertView == null)
                convertView = getLayoutInflater().inflate(R.layout.item_reminder, parent, false);

            Reminder r = reminderList.get(position);

            TextView tv = convertView.findViewById(R.id.tvReminder);
            tv.setText(String.format(Locale.getDefault(), "%02d:%02d - %s", r.getHour(), r.getMinute(), r.getMessage()));

            Switch sw = convertView.findViewById(R.id.switchEnable);
            sw.setChecked(r.isEnabled());

            sw.setOnCheckedChangeListener((buttonView, isChecked) -> {
                r.setEnabled(isChecked);
                ref.child(r.getId()).child("enabled").setValue(isChecked);
                if (isChecked) setReminder(r);
                else cancelReminder(r);
            });

            ImageButton btnDelete = convertView.findViewById(R.id.btnDelete);
            btnDelete.setOnClickListener(v -> showDeleteDialog(r)); // ⭐ Thêm dialog tại đây

            return convertView;
        }
    }
}
