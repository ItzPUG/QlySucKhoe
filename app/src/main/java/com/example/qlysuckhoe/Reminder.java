package com.example.qlysuckhoe;

public class Reminder {
    private String id;
    private String message;
    private int hour;
    private int minute;
    private boolean enabled; // trạng thái bật/tắt
    private long time;       // thời điểm báo thức (timestamp)
    private int snooze;      // báo lại sau X phút (0 = không lặp)

    public Reminder() {} // Firebase yêu cầu

    public Reminder(String id, String message, int hour, int minute) {
        this.id = id;
        this.message = message;
        this.hour = hour;
        this.minute = minute;
        this.enabled = true; // mặc định bật
        this.snooze = 0;     // mặc định không báo lại
    }

    // Getter/Setter
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public int getHour() { return hour; }
    public void setHour(int hour) { this.hour = hour; }

    public int getMinute() { return minute; }
    public void setMinute(int minute) { this.minute = minute; }

    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }

    public long getTime() { return time; }
    public void setTime(long time) { this.time = time; }

    public int getSnooze() { return snooze; }
    public void setSnooze(int snooze) { this.snooze = snooze; }
}
