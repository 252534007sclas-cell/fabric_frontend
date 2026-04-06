package com.example.textile;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.textile.ApiService;
import com.example.textile.RetrofitClient;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CategoriesActivity extends AppCompatActivity {

    private RecyclerView defectTypesRecyclerView;
    private RecyclerView qualityDistributionRecyclerView;
    private DefectTypeAdapter defectTypeAdapter;
    private QualityDistributionAdapter qualityDistributionAdapter;
    private List<DefectType> defectTypes = new ArrayList<>();
    private List<QualityDistribution> qualityDistributions = new ArrayList<>();
    private TextView totalDefectsText;
    private TextView totalScansText;
    private TextView passedCountText;
    private TextView failedCountText;

    private Map<String, Integer> defectIcons = new HashMap<>();
    private Map<String, Integer> defectColors = new HashMap<>();
    private Map<String, Integer> qualityColors = new HashMap<>();
    private DetectionHistoryManager historyManager;
    private DashboardStatsManager statsManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_categories);

        BottomNavigationView bottomNavigationView = findViewById(R.id.bottom_navigation);
        bottomNavigationView.setSelectedItemId(R.id.navigation_categories);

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
                return true;
            } else if (item.getItemId() == R.id.navigation_stock) {
                startActivity(new Intent(getApplicationContext(), StockActivity.class));
                overridePendingTransition(0, 0);
                finish();
                return true;
            } else if (item.getItemId() == R.id.navigation_reports) {
                startActivity(new Intent(getApplicationContext(), ReportActivity.class));
                overridePendingTransition(0, 0);
                finish();
                return true;
            } else if (item.getItemId() == R.id.navigation_profile) {
                startActivity(new Intent(getApplicationContext(), ProfileActivity.class));
                overridePendingTransition(0, 0);
                finish();
                return true;
            }
            return false;
        });

        // Initialize maps for icons and colors
        initializeMaps();

        historyManager = new DetectionHistoryManager(this);
        statsManager = new DashboardStatsManager(this);

        // Initialize TextViews
        totalDefectsText = findViewById(R.id.total_defects_text);
        totalScansText = findViewById(R.id.total_scans_text);
        passedCountText = findViewById(R.id.passed_count_text);
        failedCountText = findViewById(R.id.failed_count_text);

        // Initialize RecyclerViews
        defectTypesRecyclerView = findViewById(R.id.defect_types_recycler_view);
        defectTypesRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        defectTypeAdapter = new DefectTypeAdapter(this, defectTypes);
        defectTypesRecyclerView.setAdapter(defectTypeAdapter);

        qualityDistributionRecyclerView = findViewById(R.id.quality_distribution_recycler_view);
        qualityDistributionRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        qualityDistributionAdapter = new QualityDistributionAdapter(this, qualityDistributions);
        qualityDistributionRecyclerView.setAdapter(qualityDistributionAdapter);

        // Fetch data from API
        loadCategoriesData();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadCategoriesData();
    }

    private void initializeMaps() {
        defectIcons.put("Hole", R.drawable.ic_defects);
        defectIcons.put("Stain", R.drawable.ic_stain);
        defectIcons.put("Horizontal", R.drawable.ic_defects);
        defectIcons.put("Lines", R.drawable.ic_defects);
        defectIcons.put("Vertical", R.drawable.ic_defects);

        defectColors.put("Hole", R.color.icon_red);
        defectColors.put("Stain", R.color.icon_orange);
        defectColors.put("Horizontal", R.color.icon_yellow);
        defectColors.put("Lines", R.color.icon_blue);
        defectColors.put("Vertical", R.color.icon_green);

        qualityColors.put("Excellent", R.color.icon_green);
        qualityColors.put("Good", R.color.icon_blue);
        qualityColors.put("Fair", R.color.icon_yellow);
        qualityColors.put("Poor", R.color.icon_red);
    }

    private void loadCategoriesData() {
        List<DetectionHistoryManager.DetectionRecord> history = historyManager.getHistory();
        DashboardStatsManager.DashboardStats stats = statsManager.getDashboardStats();

        // Calculate defect type counts
        Map<String, Integer> defectCounts = new HashMap<>();
        int totalDefects = 0;
        for (DetectionHistoryManager.DetectionRecord record : history) {
            if (!"defect_free".equals(record.result)) {
                defectCounts.put(record.result, defectCounts.getOrDefault(record.result, 0) + 1);
                totalDefects++;
            }
        }

        // Update summary
        totalDefectsText.setText(String.valueOf(stats.defectsFound));
        totalScansText.setText("Detected in " + stats.totalScans + " scans");
        passedCountText.setText(String.valueOf(stats.passed));
        failedCountText.setText(String.valueOf(stats.defectsFound));

        // Update defect types
        defectTypes.clear();
        for (Map.Entry<String, Integer> entry : defectCounts.entrySet()) {
            String name = capitalize(entry.getKey());
            int count = entry.getValue();
            double percentage = stats.defectsFound > 0 ? (count * 100.0) / stats.defectsFound : 0;
            int icon = defectIcons.getOrDefault(name, R.drawable.ic_defects);
            int color = defectColors.getOrDefault(name, R.color.icon_red);
            defectTypes.add(new DefectType(name, count, (int) percentage, icon, color));
        }
        defectTypeAdapter.notifyDataSetChanged();

        // Update quality distribution
        // For simplicity, classify as Excellent (defect_free), Poor (defects)
        int defectFreeCount = stats.passed;
        int defectCount = stats.defectsFound;
        int total = stats.totalScans;
        qualityDistributions.clear();
        if (total > 0) {
            double excellentPerc = (defectFreeCount * 100.0) / total;
            double poorPerc = (defectCount * 100.0) / total;
            qualityDistributions.add(new QualityDistribution("Excellent", (int) excellentPerc, qualityColors.getOrDefault("Excellent", R.color.icon_green)));
            qualityDistributions.add(new QualityDistribution("Poor", (int) poorPerc, qualityColors.getOrDefault("Poor", R.color.icon_red)));
        }
        qualityDistributionAdapter.notifyDataSetChanged();
    }

    private String capitalize(String str) {
        if (str == null || str.isEmpty()) return str;
        return str.substring(0, 1).toUpperCase() + str.substring(1);
    }
}