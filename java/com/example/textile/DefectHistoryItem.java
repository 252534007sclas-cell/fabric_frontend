package com.example.textile;

public class DefectHistoryItem {
    private int statusIcon;
    private String statusText;
    private String date;
    private int defects;
    private String quality;
    private String image;

    public DefectHistoryItem(int statusIcon, String statusText, String date, int defects, String quality, String image) {
        this.statusIcon = statusIcon;
        this.statusText = statusText;
        this.date = date;
        this.defects = defects;
        this.quality = quality;
        this.image = image;
    }

    public int getStatusIcon() {
        return statusIcon;
    }

    public String getStatusText() {
        return statusText;
    }

    public String getDate() {
        return date;
    }

    public int getDefects() {
        return defects;
    }

    public String getQuality() {
        return quality;
    }

    public String getImage() {
        return image;
    }
}