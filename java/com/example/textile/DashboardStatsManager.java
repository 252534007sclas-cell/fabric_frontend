package com.example.textile;

import android.content.Context;
import android.content.SharedPreferences;

public class DashboardStatsManager {

    private static final String PREFS_NAME = "dashboard_stats";
    private static final String KEY_TOTAL_SCANS = "total_scans";
    private static final String KEY_DEFECTS_FOUND = "defects_found";

    private final SharedPreferences prefs;

    public DashboardStatsManager(Context context) {
        this.prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public void updateAfterDetection(boolean isDefectFound) {
        SharedPreferences.Editor editor = prefs.edit();
        int totalScans = prefs.getInt(KEY_TOTAL_SCANS, 0) + 1;
        editor.putInt(KEY_TOTAL_SCANS, totalScans);

        if (isDefectFound) {
            int defectsFound = prefs.getInt(KEY_DEFECTS_FOUND, 0) + 1;
            editor.putInt(KEY_DEFECTS_FOUND, defectsFound);
        }

        editor.apply();
    }

    public DashboardStats getDashboardStats() {
        int totalScans = prefs.getInt(KEY_TOTAL_SCANS, 0);
        int defectsFound = prefs.getInt(KEY_DEFECTS_FOUND, 0);
        int passed = totalScans - defectsFound;
        double defectRate = totalScans == 0 ? 0.0 : (defectsFound * 100.0) / totalScans;

        return new DashboardStats(totalScans, defectsFound, passed, defectRate);
    }

    public static class DashboardStats {
        public final int totalScans;
        public final int defectsFound;
        public final int passed;
        public final double defectRate;

        public DashboardStats(int totalScans, int defectsFound, int passed, double defectRate) {
            this.totalScans = totalScans;
            this.defectsFound = defectsFound;
            this.passed = passed;
            this.defectRate = defectRate;
        }
    }
}