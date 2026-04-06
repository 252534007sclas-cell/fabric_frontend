package com.example.textile;

public class SignupRequest {
    private String email;
    private String password;
    private String full_name;
    private int age;

    public SignupRequest(String email, String password, String full_name, int age) {
        this.email = email;
        this.password = password;
        this.full_name = full_name;
        this.age = age;
    }

    // Getters and setters
    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getFull_name() {
        return full_name;
    }

    public void setFull_name(String full_name) {
        this.full_name = full_name;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }
}