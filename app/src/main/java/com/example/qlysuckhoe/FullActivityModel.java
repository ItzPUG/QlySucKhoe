package com.example.qlysuckhoe;

public class FullActivityModel {
    private String title, type, start, duration, intensity, distance, energy, steps, notes, date;

    public FullActivityModel() {}

    public FullActivityModel(String title, String type, String start, String duration, String intensity,
                             String distance, String energy, String steps, String notes, String date) {
        this.title = title;
        this.type = type;
        this.start = start;
        this.duration = duration;
        this.intensity = intensity;
        this.distance = distance;
        this.energy = energy;
        this.steps = steps;
        this.notes = notes;
        this.date = date;
    }

    public String getTitle() { return title; }
    public String getType() { return type; }
    public String getStart() { return start; }
    public String getDuration() { return duration; }
    public String getIntensity() { return intensity; }
    public String getDistance() { return distance; }
    public String getEnergy() { return energy; }
    public String getSteps() { return steps; }
    public String getNotes() { return notes; }
    public String getDate() { return date; }

    public String getActivityType() {
        return type;
    }

    public String getStartTime() {
        return start;
    }
}
