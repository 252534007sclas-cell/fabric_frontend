package com.example.textile;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class DefectHistoryActivity extends AppCompatActivity {

    private List<DefectHistoryItem> allItems;
    private DefectHistoryAdapter adapter;
    private Chip chipAll, chipDefects, chipNoDefects, chipToday;
    private int userId;
    private DetectionHistoryManager historyManager;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_defect_history);

        userId = getSharedPreferences("user_prefs", MODE_PRIVATE).getInt("user_id", -1);

        historyManager = new DetectionHistoryManager(this);

        RecyclerView recyclerView = findViewById(R.id.recycler_view);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        allItems = new ArrayList<>();
        adapter = new DefectHistoryAdapter(allItems);
        recyclerView.setAdapter(adapter);

        chipAll = findViewById(R.id.chip_all);
        chipDefects = findViewById(R.id.chip_defects);
        chipNoDefects = findViewById(R.id.chip_no_defects);
        chipToday = findViewById(R.id.chip_today);

        loadAllDefectHistory();

        ChipGroup chipGroup = findViewById(R.id.chip_group);
        chipGroup.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.chip_all) {
                adapter.filterList(allItems);
            } else if (checkedId == R.id.chip_defects) {
                adapter.filterList(getDefectsItems());
            } else if (checkedId == R.id.chip_no_defects) {
                adapter.filterList(getNoDefectsItems());
            } else if (checkedId == R.id.chip_today) {
                adapter.filterList(getTodayItems());
            }
        });


        BottomNavigationView bottomNavigationView = findViewById(R.id.bottom_navigation);
        bottomNavigationView.setSelectedItemId(R.id.navigation_history);
        bottomNavigationView.setOnItemSelectedListener(item -> {
            if (item.getItemId() == R.id.navigation_home) {
                startActivity(new Intent(getApplicationContext(), MainActivity.class));
                overridePendingTransition(0, 0);
                finish();
                return true;
            } else if (item.getItemId() == R.id.navigation_history) {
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
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadAllDefectHistory();
    }

    private void loadAllDefectHistory() {
        List<DetectionHistoryManager.DetectionRecord> records = historyManager.getHistory();
        allItems.clear();
        for (DetectionHistoryManager.DetectionRecord record : records) {
            boolean isDefect = !"defect_free".equals(record.result);
            int statusIcon = isDefect ? R.drawable.ic_defects : R.drawable.ic_no_defect;
            String statusText = isDefect ? "Defect Detected" : "No Defect";
            String date = record.date;
            int defects = isDefect ? 1 : 0; // Assuming 1 defect per detection for simplicity
            String quality = record.defectType;
            String image = ""; // No image stored locally
            allItems.add(new DefectHistoryItem(statusIcon, statusText, date, defects, quality, image));
        }
        adapter.filterList(allItems);
        updateChipCounts();
    }

    private void updateChipCounts() {
        chipAll.setText("All (" + allItems.size() + ")");
        chipDefects.setText("Defects (" + getDefectsItems().size() + ")");
        chipNoDefects.setText("No Defects (" + getNoDefectsItems().size() + ")");
        chipToday.setText("Today (" + getTodayItems().size() + ")");
    }

    private List<DefectHistoryItem> getDefectsItems() {
        return allItems.stream().filter(item -> "Defect Detected".equals(item.getStatusText())).collect(Collectors.toList());
    }

    private List<DefectHistoryItem> getNoDefectsItems() {
        return allItems.stream().filter(item -> "No Defect".equals(item.getStatusText())).collect(Collectors.toList());
    }

    private List<DefectHistoryItem> getTodayItems() {
        String todayDate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
        return allItems.stream().filter(item -> item.getDate().startsWith(todayDate)).collect(Collectors.toList());
    }

}