package com.example.qlysuckhoe;

import android.app.AlarmManager;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.util.Log;

import androidx.core.app.NotificationCompat;

import java.util.Calendar;

public class ReminderReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        Log.d("ReminderReceiver", "Đã nhận broadcast → tạo thông báo");

        String message = intent.getStringExtra("message");
        int snoozeMinutes = intent.getIntExtra("snooze_minutes", 0);

        if (message == null || message.isEmpty()) {
            message = "💧 Đến giờ rồi, nhớ uống nước nhé!";
        }

        // Hiển thị notification
        showNotification(context, message);

        // Nếu chọn snooze > 0 → báo lại sau X phút
        if (snoozeMinutes > 0) {
            scheduleSnooze(context, message, snoozeMinutes);
        } else {
            // Không snooze → hẹn lại ngày mai
            rescheduleForNextDay(context, message);
        }
    }

    private void showNotification(Context context, String message) {
        String channelId = "reminder_channel_id";
        NotificationManager manager =
                (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    channelId,
                    "Nhắc nhở sức khỏe",
                    NotificationManager.IMPORTANCE_HIGH
            );
            channel.setDescription("Kênh hiển thị nhắc nhở sức khỏe định kỳ");
            manager.createNotificationChannel(channel);
        }

        Intent openIntent = new Intent(context, MainActivity.class);
        openIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        PendingIntent pendingIntent = PendingIntent.getActivity(
                context, 0, openIntent, PendingIntent.FLAG_IMMUTABLE
        );

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, channelId)
                .setSmallIcon(R.drawable.ic_launcher_foreground)
                .setContentTitle("⏰ HEALTHCARE THÔNG BÁO")
                .setContentText(message)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .setContentIntent(pendingIntent);

        manager.notify((int) System.currentTimeMillis(), builder.build());
    }

    private void scheduleSnooze(Context context, String message, int minutes) {
        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        Intent newIntent = new Intent(context, ReminderReceiver.class);
        newIntent.putExtra("message", message);
        newIntent.putExtra("snooze_minutes", minutes);

        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                context,
                message.hashCode(),
                newIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        Calendar next = Calendar.getInstance();
        next.add(Calendar.MINUTE, minutes);

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
                    !alarmManager.canScheduleExactAlarms()) {
                Log.w("ReminderReceiver", "⚠️ Chưa có quyền đặt báo thức chính xác → bỏ qua snooze");
                return;
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                alarmManager.setExactAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        next.getTimeInMillis(),
                        pendingIntent
                );
            } else {
                alarmManager.setExact(
                        AlarmManager.RTC_WAKEUP,
                        next.getTimeInMillis(),
                        pendingIntent
                );
            }

            Log.d("ReminderReceiver", "🔁 Đã đặt báo lại sau " + minutes + " phút.");
        } catch (SecurityException e) {
            Log.e("ReminderReceiver", "🚫 Không thể đặt snooze: " + e.getMessage());
        }
    }

    private void rescheduleForNextDay(Context context, String message) {
        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        Intent newIntent = new Intent(context, ReminderReceiver.class);
        newIntent.putExtra("message", message);

        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                context,
                message.hashCode(),
                newIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        Calendar next = Calendar.getInstance();
        next.add(Calendar.DAY_OF_MONTH, 1);
        next.set(Calendar.SECOND, 0);

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
                    !alarmManager.canScheduleExactAlarms()) {
                Log.w("ReminderReceiver", "⚠️ Ứng dụng chưa được cấp quyền đặt báo thức chính xác");
                return;
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                alarmManager.setExactAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        next.getTimeInMillis(),
                        pendingIntent
                );
            } else {
                alarmManager.setExact(
                        AlarmManager.RTC_WAKEUP,
                        next.getTimeInMillis(),
                        pendingIntent
                );
            }

            Log.d("ReminderReceiver", "⏰ Đã lên lịch lại cho ngày mai.");
        } catch (SecurityException e) {
            Log.e("ReminderReceiver", "🚫 Không thể đặt lại báo thức chính xác: " + e.getMessage());
        }
    }
}
