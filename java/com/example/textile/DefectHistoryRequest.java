package com.example.textile;

public class DefectHistoryRequest {
    private int user_id;
    private String filter;

    public DefectHistoryRequest(int user_id, String filter) {
        this.user_id = user_id;
        this.filter = filter;
    }

    public int getUser_id() {
        return user_id;
    }

    public void setUser_id(int user_id) {
        this.user_id = user_id;
    }

    public String getFilter() {
        return filter;
    }

    public void setFilter(String filter) {
        this.filter = filter;
    }
}