package com.example.qlysuckhoe;

import java.util.HashMap;
import java.util.Map;

public class HealthProfile {
    private String id;
    private String userId;
    private String fullName;
    private String birthDate;
    private int age;
    private String gender;
    private double height;
    private double weight;
    private String bloodPressure;
    private int heartRate;
    private String phone;
    private String note;
    private Map<String, HistoryEntry> history; // ✅ thêm phần lịch sử

    public HealthProfile() {
        history = new HashMap<>();
    }

    public HealthProfile(String id, String userId, String fullName, String birthDate,
                         int age, String gender, double height, double weight,
                         String bloodPressure, int heartRate, String phone, String note) {
        this.id = id;
        this.userId = userId;
        this.fullName = fullName;
        this.birthDate = birthDate;
        this.age = age;
        this.gender = gender;
        this.height = height;
        this.weight = weight;
        this.bloodPressure = bloodPressure;
        this.heartRate = heartRate;
        this.phone = phone;
        this.note = note;
        this.history = new HashMap<>();
    }

    // --- Getter + Setter ---
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getBirthDate() { return birthDate; }
    public void setBirthDate(String birthDate) { this.birthDate = birthDate; }

    public int getAge() { return age; }
    public void setAge(int age) { this.age = age; }

    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }

    public double getHeight() { return height; }
    public void setHeight(double height) { this.height = height; }

    public double getWeight() { return weight; }
    public void setWeight(double weight) { this.weight = weight; }

    public String getBloodPressure() { return bloodPressure; }
    public void setBloodPressure(String bloodPressure) { this.bloodPressure = bloodPressure; }

    public int getHeartRate() { return heartRate; }
    public void setHeartRate(int heartRate) { this.heartRate = heartRate; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }

    public Map<String, HistoryEntry> getHistory() { return history; }
    public void setHistory(Map<String, HistoryEntry> history) { this.history = history; }

    // --- Tính BMI ---
    public double getBmi() {
        if (height > 0) {
            return Math.round((weight / ((height / 100.0) * (height / 100.0))) * 10.0) / 10.0;
        }
        return 0;
    }

    public void setBmi(double bmi) {
    }
}
