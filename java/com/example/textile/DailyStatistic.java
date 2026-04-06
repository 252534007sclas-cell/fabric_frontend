package com.example.textile;

public class DailyStatistic {
    private final String date;
    private final int defects;
    private final int noDefects;

    public DailyStatistic(String date, int defects, int noDefects) {
        this.date = date;
        this.defects = defects;
        this.noDefects = noDefects;
    }

    public String getDate() {
        return date;
    }

    public int getDefects() {
        return defects;
    }

    public int getNoDefects() {
        return noDefects;
    }
}