package com.example.textile;

import com.google.gson.annotations.SerializedName;

public class StockItem {
    @SerializedName("item_name")
    private String name;
    private String sku;
    private String category;
    private int quantity;
    private String status;

    public StockItem(String name, String sku, String category) {
        this.name = name;
        this.sku = sku;
        this.category = category;
        this.quantity = 0;
        this.status = "Out of Stock";
    }

    public StockItem(String name, String sku, String category, int quantity, String status) {
        this.name = name;
        this.sku = sku;
        this.category = category;
        this.quantity = quantity;
        this.status = status;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getSku() {
        return sku;
    }

    public void setSku(String sku) {
        this.sku = sku;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public String getStatus() {
        return status != null ? status : "Out of Stock";
    }

    public void setStatus(String status) {
        this.status = status;
    }
}