package com.example.qlysuckhoe;

public class HistoryEntry {
    private double weight;
    private double bmi;

    public HistoryEntry() {}

    public HistoryEntry(double weight, double bmi) {
        this.weight = weight;
        this.bmi = bmi;
    }

    public double getWeight() { return weight; }
    public void setWeight(double weight) { this.weight = weight; }

    public double getBmi() { return bmi; }
    public void setBmi(double bmi) { this.bmi = bmi; }
}
