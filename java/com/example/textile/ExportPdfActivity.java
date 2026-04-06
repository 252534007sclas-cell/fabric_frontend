package com.example.textile;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import android.graphics.pdf.PdfDocument;
import android.graphics.Canvas;
import android.graphics.Bitmap;
import android.provider.MediaStore;
import android.content.ContentValues;
import android.os.Environment;
import android.widget.Toast;
import android.net.Uri;
import java.io.IOException;
import java.io.OutputStream;
import android.view.View;
import android.widget.ScrollView;
import android.widget.Button;
import android.widget.TextView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ExportPdfActivity extends AppCompatActivity {

    private DetectionHistoryManager historyManager;
    private DashboardStatsManager statsManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_export_pdf);

        Button exportButton = findViewById(R.id.export_button);
        exportButton.setOnClickListener(v -> exportToPdf());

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
    }

    private void loadReportData() {
        DashboardStatsManager.DashboardStats stats = statsManager.getDashboardStats();
        List<DetectionHistoryManager.DetectionRecord> history = historyManager.getHistory();

        // Update summary
        ((TextView) findViewById(R.id.total_scans_value)).setText(String.valueOf(stats.totalScans));
        double successRate = stats.totalScans == 0 ? 0 : (stats.passed * 100.0) / stats.totalScans;
        ((TextView) findViewById(R.id.success_rate_value)).setText(String.format("%.1f%%", successRate));
        ((TextView) findViewById(R.id.defective_fabrics_count)).setText(String.valueOf(stats.defectsFound));
        ((TextView) findViewById(R.id.non_defective_fabrics_count)).setText(String.valueOf(stats.passed));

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

    private void exportToPdf() {
        ScrollView scrollView = findViewById(R.id.scroll_view);
        View content = scrollView.getChildAt(0);

        // Measure the content
        content.measure(View.MeasureSpec.makeMeasureSpec(scrollView.getWidth(), View.MeasureSpec.EXACTLY),
                        View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
        int width = scrollView.getWidth();
        int height = content.getMeasuredHeight();

        // Create bitmap
        Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        content.layout(0, 0, width, height);
        content.draw(canvas);

        // Create PDF
        PdfDocument document = new PdfDocument();
        PdfDocument.PageInfo pageInfo = new PdfDocument.PageInfo.Builder(width, height, 1).create();
        PdfDocument.Page page = document.startPage(pageInfo);
        Canvas pdfCanvas = page.getCanvas();
        pdfCanvas.drawBitmap(bitmap, 0, 0, null);
        document.finishPage(page);

        // Save to Downloads
        ContentValues values = new ContentValues();
        values.put(MediaStore.MediaColumns.DISPLAY_NAME, "fabric_inspection_report.pdf");
        values.put(MediaStore.MediaColumns.MIME_TYPE, "application/pdf");
        values.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS);

        Uri uri = getContentResolver().insert(MediaStore.Files.getContentUri("external"), values);
        if (uri != null) {
            try (OutputStream out = getContentResolver().openOutputStream(uri)) {
                document.writeTo(out);
                Toast.makeText(this, "PDF exported to Downloads", Toast.LENGTH_SHORT).show();
                // Open PDF
                Intent intent = new Intent(Intent.ACTION_VIEW);
                intent.setDataAndType(uri, "application/pdf");
                intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                startActivity(intent);
            } catch (IOException e) {
                e.printStackTrace();
                Toast.makeText(this, "Failed to export PDF", Toast.LENGTH_SHORT).show();
            }
        } else {
            Toast.makeText(this, "Failed to create PDF file", Toast.LENGTH_SHORT).show();
        }
        document.close();
    }
}
