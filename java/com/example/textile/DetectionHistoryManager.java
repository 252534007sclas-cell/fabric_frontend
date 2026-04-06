package com.example.textile;

import android.content.Context;
import android.content.SharedPreferences;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.lang.reflect.Type;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class DetectionHistoryManager {

    private static final String PREFS_NAME = "detection_history";
    private static final String KEY_HISTORY = "history";
    private static final int MAX_HISTORY_SIZE = 1000; // Limit to prevent unlimited growth

    private final SharedPreferences prefs;
    private final Gson gson;

    public DetectionHistoryManager(Context context) {
        this.prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        this.gson = new Gson();
    }

    public void addDetection(String result, String defectType) {
        List<DetectionRecord> history = getHistory();
        String currentDate = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date());
        history.add(0, new DetectionRecord(currentDate, result, defectType)); // Add to beginning

        // Limit size
        if (history.size() > MAX_HISTORY_SIZE) {
            history = history.subList(0, MAX_HISTORY_SIZE);
        }

        saveHistory(history);
    }

    public List<DetectionRecord> getHistory() {
        String json = prefs.getString(KEY_HISTORY, "[]");
        Type type = new TypeToken<List<DetectionRecord>>(){}.getType();
        return gson.fromJson(json, type);
    }

    private void saveHistory(List<DetectionRecord> history) {
        String json = gson.toJson(history);
        prefs.edit().putString(KEY_HISTORY, json).apply();
    }

    public static class DetectionRecord {
        public final String date;
        public final String result; // "defect_free" or defect type
        public final String defectType;

        public DetectionRecord(String date, String result, String defectType) {
            this.date = date;
            this.result = result;
            this.defectType = defectType;
        }
    }
}