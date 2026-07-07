package com.example.qlysuckhoe;

public class UserModel {
    private String uid;
    private String name;
    private String role; // "admin" hoặc "user"

    public UserModel() {}

    public UserModel(String uid, String name, String role) {
        this.uid = uid;
        this.name = name;
        this.role = role;
    }

    public String getUid() { return uid; }
    public String getName() { return name; }
    public String getRole() { return role; }
}
