package com.example.textile;

public class DefectType {
    private final String name;
    private final int detectedCount;
    private final int percentage;
    private final int iconResId;
    private final int colorResId;

    public DefectType(String name, int detectedCount, int percentage, int iconResId, int colorResId) {
        this.name = name;
        this.detectedCount = detectedCount;
        this.percentage = percentage;
        this.iconResId = iconResId;
        this.colorResId = colorResId;
    }

    public String getName() {
        return name;
    }

    public int getDetectedCount() {
        return detectedCount;
    }

    public int getPercentage() {
        return percentage;
    }

    public int getIconResId() {
        return iconResId;
    }

    public int getColorResId() {
        return colorResId;
    }
}