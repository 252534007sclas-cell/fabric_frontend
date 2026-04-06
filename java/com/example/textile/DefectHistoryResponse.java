package com.example.textile;

import java.util.List;

public class DefectHistoryResponse {
    private String status;
    private String message;
    private List<DefectHistoryData> data;

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public List<DefectHistoryData> getData() {
        return data;
    }

    public void setData(List<DefectHistoryData> data) {
        this.data = data;
    }

    public static class DefectHistoryData {
        private int id;
        private String status;
        private String defects;
        private String quality;
        private String date;
        private String image;

        public int getId() {
            return id;
        }

        public void setId(int id) {
            this.id = id;
        }

        public String getStatus() {
            return status;
        }

        public void setStatus(String status) {
            this.status = status;
        }

        public String getDefects() {
            return defects;
        }

        public void setDefects(String defects) {
            this.defects = defects;
        }

        public String getQuality() {
            return quality;
        }

        public void setQuality(String quality) {
            this.quality = quality;
        }

        public String getDate() {
            return date;
        }

        public void setDate(String date) {
            this.date = date;
        }

        public String getImage() {
            return image;
        }

        public void setImage(String image) {
            this.image = image;
        }
    }
}