package com.example.textile;

public class QualityDistribution {
    private final String name;
    private final int percentage;
    private final int colorResId;

    public QualityDistribution(String name, int percentage, int colorResId) {
        this.name = name;
        this.percentage = percentage;
        this.colorResId = colorResId;
    }

    public String getName() {
        return name;
    }

    public int getPercentage() {
        return percentage;
    }

    public int getColorResId() {
        return colorResId;
    }
}