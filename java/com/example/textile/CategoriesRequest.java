package com.example.textile;

public class CategoriesRequest {
    private int user_id;

    public CategoriesRequest(int userId) {
        this.user_id = userId;
    }

    public int getUser_id() {
        return user_id;
    }

    public void setUser_id(int user_id) {
        this.user_id = user_id;
    }
}