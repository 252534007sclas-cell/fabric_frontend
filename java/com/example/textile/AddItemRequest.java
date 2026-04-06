package com.example.textile;

public class AddItemRequest {
    private int user_id;
    private String item_name;
    private String sku;
    private String category;
    private int quantity;

    public AddItemRequest(int user_id, String item_name, String sku, String category, int quantity) {
        this.user_id = user_id;
        this.item_name = item_name;
        this.sku = sku;
        this.category = category;
        this.quantity = quantity;
    }

    // Getters
    public int getUser_id() {
        return user_id;
    }

    public String getItem_name() {
        return item_name;
    }

    public String getSku() {
        return sku;
    }

    public String getCategory() {
        return category;
    }

    public int getQuantity() {
        return quantity;
    }
}