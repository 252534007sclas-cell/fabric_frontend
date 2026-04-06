package com.example.textile;

import java.util.List;

public class StockResponse {
    private String status;
    private String message;
    private StockSummary summary;
    private List<StockItem> items;

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public StockSummary getSummary() {
        return summary;
    }

    public void setSummary(StockSummary summary) {
        this.summary = summary;
    }

    public List<StockItem> getItems() {
        return items;
    }

    public void setItems(List<StockItem> items) {
        this.items = items;
    }
}