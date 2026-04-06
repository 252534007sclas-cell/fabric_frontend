package com.example.textile;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ReportActivity extends AppCompatActivity {

    private DetectionHistoryManager historyManager;
    private DashboardStatsManager statsManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_report);

        BottomNavigationView bottomNavigationView = findViewById(R.id.bottom_navigation);
        bottomNavigationView.setSelectedItemId(R.id.navigation_reports);

        bottomNavigationView.setOnItemSelectedListener(item -> {
            if (item.getItemId() == R.id.navigation_home) {
                startActivity(new Intent(getApplicationContext(), MainActivity.class));
                overridePendingTransition(0, 0);
                finish();
                return true;
            } else if (item.getItemId() == R.id.navigation_history) {
                startActivity(new Intent(getApplicationContext(), DefectHistoryActivity.class));
                overridePendingTransition(0, 0);
                finish();
                return true;
            } else if (item.getItemId() == R.id.navigation_categories) {
                startActivity(new Intent(getApplicationContext(), CategoriesActivity.class));
                overridePendingTransition(0, 0);
                finish();
                return true;
            } else if (item.getItemId() == R.id.navigation_stock) {
                startActivity(new Intent(getApplicationContext(), StockActivity.class));
                overridePendingTransition(0, 0);
                finish();
                return true;
            } else if (item.getItemId() == R.id.navigation_reports) {
                return true;
            } else if (item.getItemId() == R.id.navigation_profile) {
                startActivity(new Intent(getApplicationContext(), ProfileActivity.class));
                overridePendingTransition(0, 0);
                finish();
                return true;
            }
            return false;
        });

        int userId = getSharedPreferences("user_prefs", MODE_PRIVATE).getInt("user_id", -1);
        if (userId == -1) {
            Toast.makeText(this, "User not logged in", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        historyManager = new DetectionHistoryManager(this);
        statsManager = new DashboardStatsManager(this);

        RecyclerView recyclerView = findViewById(R.id.daily_stats_recycler_view);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // Load local report data
        loadReportData();

        findViewById(R.id.export_pdf_card).setOnClickListener(v -> {
            startActivity(new Intent(getApplicationContext(), ExportPdfActivity.class));
            overridePendingTransition(0, 0);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadReportData();
    }

    private void loadReportData() {
        DashboardStatsManager.DashboardStats stats = statsManager.getDashboardStats();
        List<DetectionHistoryManager.DetectionRecord> history = historyManager.getHistory();

        // Update summary
        ((TextView) findViewById(R.id.total_scans_text)).setText(String.valueOf(stats.totalScans));
        double successRate = stats.totalScans == 0 ? 0 : (stats.passed * 100.0) / stats.totalScans;
        ((TextView) findViewById(R.id.success_rate_text)).setText(String.format("%.1f%%", successRate));
        ((TextView) findViewById(R.id.defects_text)).setText(String.valueOf(stats.defectsFound));
        ((TextView) findViewById(R.id.passed_text)).setText(String.valueOf(stats.passed));

        // Calculate daily stats
        Map<String, int[]> dailyMap = new HashMap<>();
        for (DetectionHistoryManager.DetectionRecord record : history) {
            String date = record.date.split(" ")[0]; // Extract date part
            int[] counts = dailyMap.getOrDefault(date, new int[2]); // [defects, passed]
            if ("defect_free".equals(record.result)) {
                counts[1]++;
            } else {
                counts[0]++;
            }
            dailyMap.put(date, counts);
        }

        List<DailyStatistic> dailyStatistics = new ArrayList<>();
        for (Map.Entry<String, int[]> entry : dailyMap.entrySet()) {
            dailyStatistics.add(new DailyStatistic(entry.getKey(), entry.getValue()[0], entry.getValue()[1]));
        }

        // Sort by date descending
        dailyStatistics.sort((a, b) -> b.getDate().compareTo(a.getDate()));

        DailyStatsAdapter adapter = new DailyStatsAdapter(dailyStatistics);
        RecyclerView recyclerView = findViewById(R.id.daily_stats_recycler_view);
        recyclerView.setAdapter(adapter);
    }
}