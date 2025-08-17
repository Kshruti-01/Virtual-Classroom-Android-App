package com.example.virtualclassroom;

public class student {
    private String name;
    private String email;
    private String role;
    private String phone;

    // 🔹 Empty constructor is required for Firebase
    public student() {
    }

    // 🔹 Full constructor
    public student(String name, String email, String role, String phone) {
        this.name = name;
        this.email = email;
        this.role = role;
        this.phone = phone;
    }

    // 🔹 Getters and Setters
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }
}
