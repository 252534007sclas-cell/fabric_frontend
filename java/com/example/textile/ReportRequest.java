package com.example.textile;

public class ReportRequest {
    private int user_id;
    private int days;

    public ReportRequest(int user_id, int days) {
        this.user_id = user_id;
        this.days = days;
    }

    public int getUser_id() {
        return user_id;
    }

    public int getDays() {
        return days;
    }
}