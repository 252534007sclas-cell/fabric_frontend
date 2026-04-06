package com.example.textile;

import android.app.Dialog;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.content.SharedPreferences;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.textile.FabricDefectDetector;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.io.IOException;

public class MainActivity extends AppCompatActivity {

    private static final int PICK_IMAGE_REQUEST = 1;

    private TextView totalScansValue;
    private TextView defectsFoundValue;
    private TextView passedValue;
    private TextView defectRateValue;

    private FabricDefectDetector detector;
    private DashboardStatsManager statsManager;
    private DetectionHistoryManager historyManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        try {
            detector = new FabricDefectDetector(this);
        } catch (IOException e) {
            Toast.makeText(this, "Failed to load model", Toast.LENGTH_SHORT).show();
            finish();
        }

        statsManager = new DashboardStatsManager(this);
        historyManager = new DetectionHistoryManager(this);

        // Total Scans Card
        View totalScansCard = findViewById(R.id.total_scans_card);
        ImageView totalScansIcon = totalScansCard.findViewById(R.id.info_icon);
        TextView totalScansTitle = totalScansCard.findViewById(R.id.info_title);
        totalScansValue = totalScansCard.findViewById(R.id.info_value);

        totalScansIcon.setImageResource(R.drawable.ic_scan);
        totalScansTitle.setText("Total Scans");

        // Defects Found Card
        View defectsFoundCard = findViewById(R.id.defects_found_card);
        ImageView defectsFoundIcon = defectsFoundCard.findViewById(R.id.info_icon);
        TextView defectsFoundTitle = defectsFoundCard.findViewById(R.id.info_title);
        defectsFoundValue = defectsFoundCard.findViewById(R.id.info_value);

        defectsFoundIcon.setImageResource(R.drawable.ic_defects);
        defectsFoundTitle.setText("Defects Found");

        // Passed Card
        View passedCard = findViewById(R.id.passed_card);
        ImageView passedIcon = passedCard.findViewById(R.id.info_icon);
        TextView passedTitle = passedCard.findViewById(R.id.info_title);
        passedValue = passedCard.findViewById(R.id.info_value);

        passedIcon.setImageResource(R.drawable.ic_passed);
        passedTitle.setText("Passed");

        // Defect Rate Card
        View defectRateCard = findViewById(R.id.defect_rate_card);
        ImageView defectRateIcon = defectRateCard.findViewById(R.id.info_icon);
        TextView defectRateTitle = defectRateCard.findViewById(R.id.info_title);
        defectRateValue = defectRateCard.findViewById(R.id.info_value);

        defectRateIcon.setImageResource(R.drawable.ic_defect_rate);
        defectRateTitle.setText("Defect Rate");

        // Load initial stats from SharedPreferences
        updateDashboardUI();

        Button uploadButton = findViewById(R.id.upload_button);
        uploadButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                SharedPreferences sharedPref = getSharedPreferences("subscription_prefs", MODE_PRIVATE);
                boolean isPremium = sharedPref.getBoolean("is_premium_user", false);
                if (isPremium) {
                    startImagePicker();
                } else {
                    startActivity(new Intent(MainActivity.this, SubscriptionActivity.class));
                }
            }
        });

        // If launched after subscription and user is premium, open picker automatically
        boolean openAfterSubscribe = getIntent().getBooleanExtra("open_picker_after_subscribe", false);
        if (openAfterSubscribe) {
            SharedPreferences sharedPref = getSharedPreferences("subscription_prefs", MODE_PRIVATE);
            boolean isPremium = sharedPref.getBoolean("is_premium_user", false);
            if (isPremium) startImagePicker();
        }

        BottomNavigationView bottomNavigationView = findViewById(R.id.bottom_navigation);
        bottomNavigationView.setOnItemSelectedListener(item -> {
            if (item.getItemId() == R.id.navigation_history) {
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
    }

    private void startImagePicker() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        startActivityForResult(intent, PICK_IMAGE_REQUEST);
    }

    private void updateDashboardUI() {
        DashboardStatsManager.DashboardStats stats = statsManager.getDashboardStats();
        totalScansValue.setText(String.valueOf(stats.totalScans));
        defectsFoundValue.setText(String.valueOf(stats.defectsFound));
        passedValue.setText(String.valueOf(stats.passed));
        defectRateValue.setText(String.format("%.1f%%", stats.defectRate));
    }

    private void showDetectionResult(FabricDefectDetector.Result result, Bitmap bitmap) {
        Dialog dialog = new Dialog(this);
        dialog.setContentView(R.layout.dialog_detection_result);
        dialog.setCancelable(false);

        TextView title = dialog.findViewById(R.id.result_title);
        ImageView imageView = dialog.findViewById(R.id.result_image);
        TextView message = dialog.findViewById(R.id.result_message);
        Button okButton = dialog.findViewById(R.id.ok_button);
        TextView similarLabel = dialog.findViewById(R.id.similar_label);
        ImageView similarImageView = dialog.findViewById(R.id.similar_image);

        imageView.setImageBitmap(bitmap);
        title.setText("Fabric Inspection Result");
        if ("defect_free".equals(result.label)) {
            message.setText("The fabric is defect-free!");
        } else {
            message.setText("Defect detected: " + result.label);
        }
        similarLabel.setVisibility(View.GONE);
        similarImageView.setVisibility(View.GONE);
        okButton.setVisibility(View.VISIBLE);
        okButton.setOnClickListener(v -> dialog.dismiss());

        dialog.show();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK && data != null && data.getData() != null) {
            Uri imageUri = data.getData();
            try {
                Bitmap bitmap = MediaStore.Images.Media.getBitmap(getContentResolver(), imageUri);
                FabricDefectDetector.Result result = detector.detect(bitmap);
                boolean isDefectFound = !"defect_free".equals(result.label);
                statsManager.updateAfterDetection(isDefectFound);
                historyManager.addDetection(result.label, result.label);
                updateDashboardUI();
                showDetectionResult(result, bitmap);
            } catch (IOException e) {
                Toast.makeText(this, "Failed to load image", Toast.LENGTH_SHORT).show();
            }
        }
    }
}