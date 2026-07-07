package com.example.qlysuckhoe;

public class ActivityModel {
    private String key;
    private String title;
    private String duration;
    private String distance;
    private String notes;
    private String date;

    // 🔹 Các trường mở rộng (dùng cho DetailActivity)
    private String activityType;
    private String startTime;
    private String intensity;
    private String energy;
    private String steps;

    // 🔸 Constructor rỗng cho Firebase
    public ActivityModel() {}

    // 🔸 Constructor đầy đủ (để dễ khởi tạo khi load dữ liệu)
    public ActivityModel(String title, String activityType, String startTime,
                         String duration, String intensity, String distance,
                         String energy, String steps, String notes, String date) {
        this.title = title;
        this.activityType = activityType;
        this.startTime = startTime;
        this.duration = duration;
        this.intensity = intensity;
        this.distance = distance;
        this.energy = energy;
        this.steps = steps;
        this.notes = notes;
        this.date = date;
    }

    // 🔹 Getter & Setter
    public String getKey() {
        return key;
    }

    public void setKey(String key) {
        this.key = key;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDuration() {
        return duration;
    }

    public void setDuration(String duration) {
        this.duration = duration;
    }

    public String getDistance() {
        return distance;
    }

    public void setDistance(String distance) {
        this.distance = distance;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getActivityType() {
        return activityType;
    }

    public void setActivityType(String activityType) {
        this.activityType = activityType;
    }

    public String getStartTime() {
        return startTime;
    }

    public void setStartTime(String startTime) {
        this.startTime = startTime;
    }

    public String getIntensity() {
        return intensity;
    }

    public void setIntensity(String intensity) {
        this.intensity = intensity;
    }

    public String getEnergy() {
        return energy;
    }

    public void setEnergy(String energy) {
        this.energy = energy;
    }

    public String getSteps() {
        return steps;
    }

    public void setSteps(String steps) {
        this.steps = steps;
    }
}
