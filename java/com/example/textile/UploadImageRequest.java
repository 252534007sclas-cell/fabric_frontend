package com.example.textile;

public class UploadImageRequest {
    private int user_id;
    private String image;

    public UploadImageRequest(int userId, String image) {
        this.user_id = userId;
        this.image = image;
    }

    public int getUserId() {
        return user_id;
    }

    public void setUserId(int userId) {
        this.user_id = userId;
    }

    public String getImage() {
        return image;
    }

    public void setImage(String image) {
        this.image = image;
    }
}
