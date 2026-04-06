package com.example.textile;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class StockActivity extends AppCompatActivity {

    private TextView totalItemsText;
    private TextView inStockText;
    private TextView outOfStockText;
    private TextView criticalText;
    private RecyclerView recyclerView;
    private StockAdapter adapter;
    private Button addItemButton;
    private ProgressBar loadingProgress;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_stock);

        totalItemsText = findViewById(R.id.total_items_text);
        inStockText = findViewById(R.id.in_stock_text);
        outOfStockText = findViewById(R.id.low_stock_text);
        criticalText = findViewById(R.id.critical_text);
        addItemButton = findViewById(R.id.add_item_button);
        loadingProgress = findViewById(R.id.loading_progress);

        BottomNavigationView bottomNavigationView = findViewById(R.id.bottom_navigation);
        bottomNavigationView.setSelectedItemId(R.id.navigation_stock);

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

        recyclerView = findViewById(R.id.stock_recycler_view);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        adapter = new StockAdapter(new ArrayList<>());
        recyclerView.setAdapter(adapter);

        addItemButton.setOnClickListener(v -> showAddItemDialog());

        loadStockData();
    }

    private void loadStockData() {
        int userId = getSharedPreferences("user_prefs", MODE_PRIVATE).getInt("user_id", -1);
        if (userId == -1) {
            Toast.makeText(this, "User not logged in", Toast.LENGTH_SHORT).show();
            return;
        }

        loadingProgress.setVisibility(View.VISIBLE);
        addItemButton.setEnabled(false);

        ApiService apiService = RetrofitClient.getClient().create(ApiService.class);
        StockRequest request = new StockRequest(userId);

        Call<StockResponse> call = apiService.getStockInventory(request);
        call.enqueue(new Callback<StockResponse>() {
            @Override
            public void onResponse(Call<StockResponse> call, Response<StockResponse> response) {
                loadingProgress.setVisibility(View.GONE);
                addItemButton.setEnabled(true);
                if (response.isSuccessful() && response.body() != null) {
                    StockResponse stockResponse = response.body();
                    if ("success".equals(stockResponse.getStatus())) {
                        updateUI(stockResponse);
                    } else {
                        Toast.makeText(StockActivity.this, stockResponse.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(StockActivity.this, "Failed to load stock data", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<StockResponse> call, Throwable t) {
                loadingProgress.setVisibility(View.GONE);
                addItemButton.setEnabled(true);
                Toast.makeText(StockActivity.this, "Network error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showAddItemDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        LayoutInflater inflater = getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.dialog_add_item, null);
        builder.setView(dialogView);

        EditText itemNameEdit = dialogView.findViewById(R.id.item_name_edit);
        EditText skuEdit = dialogView.findViewById(R.id.sku_edit);
        EditText categoryEdit = dialogView.findViewById(R.id.category_edit);
        EditText quantityEdit = dialogView.findViewById(R.id.quantity_edit);

        builder.setTitle("Add New Item")
                .setPositiveButton("Add", (dialog, which) -> {
                    String itemName = itemNameEdit.getText().toString().trim();
                    String sku = skuEdit.getText().toString().trim();
                    String category = categoryEdit.getText().toString().trim();
                    String quantityStr = quantityEdit.getText().toString().trim();

                    if (itemName.isEmpty() || sku.isEmpty() || category.isEmpty() || quantityStr.isEmpty()) {
                        Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    int quantity;
                    try {
                        quantity = Integer.parseInt(quantityStr);
                    } catch (NumberFormatException e) {
                        Toast.makeText(this, "Invalid quantity", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    addNewItem(itemName, sku, category, quantity);
                })
                .setNegativeButton("Cancel", null);

        builder.create().show();
    }

    private void updateUI(StockResponse stockResponse) {
        StockSummary summary = stockResponse.getSummary();
        totalItemsText.setText(String.valueOf(summary.getTotal_items()));
        inStockText.setText(String.valueOf(summary.getIn_stock()));

        // Count out of stock as items with quantity <= 0
        int outOfStockCount = 0;
        for (StockItem item : stockResponse.getItems()) {
            if (item.getQuantity() <= 0) {
                outOfStockCount++;
            }
        }
        outOfStockText.setText(String.valueOf(outOfStockCount));

        criticalText.setText(String.valueOf(summary.getCritical()));

        List<StockItem> items = stockResponse.getItems();
        adapter.updateItems(items);
    }

    private void addNewItem(String itemName, String sku, String category, int quantity) {
        int userId = getSharedPreferences("user_prefs", MODE_PRIVATE).getInt("user_id", -1);
        if (userId == -1) {
            Toast.makeText(this, "User not logged in", Toast.LENGTH_SHORT).show();
            return;
        }

        loadingProgress.setVisibility(View.VISIBLE);
        addItemButton.setEnabled(false);

        ApiService apiService = RetrofitClient.getClient().create(ApiService.class);
        AddItemRequest request = new AddItemRequest(userId, itemName, sku, category, quantity);

        Call<AddItemResponse> call = apiService.addStockItem(request);
        call.enqueue(new Callback<AddItemResponse>() {
            @Override
            public void onResponse(Call<AddItemResponse> call, Response<AddItemResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    AddItemResponse addResponse = response.body();
                    if ("success".equals(addResponse.getStatus())) {
                        Toast.makeText(StockActivity.this, addResponse.getMessage(), Toast.LENGTH_SHORT).show();
                        loadStockData(); // Refresh the list
                    } else {
                        loadingProgress.setVisibility(View.GONE);
                        addItemButton.setEnabled(true);
                        Toast.makeText(StockActivity.this, addResponse.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                } else {
                    loadingProgress.setVisibility(View.GONE);
                    addItemButton.setEnabled(true);
                    Toast.makeText(StockActivity.this, "Failed to add item", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<AddItemResponse> call, Throwable t) {
                loadingProgress.setVisibility(View.GONE);
                addItemButton.setEnabled(true);
                Toast.makeText(StockActivity.this, "Network error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}