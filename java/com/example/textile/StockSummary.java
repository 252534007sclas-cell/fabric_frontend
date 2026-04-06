package com.example.textile;

public class StockSummary {
    private int total_items;
    private int in_stock;
    private int low_stock;
    private int critical;
    private int out_of_stock;

    public int getTotal_items() {
        return total_items;
    }

    public void setTotal_items(int total_items) {
        this.total_items = total_items;
    }

    public int getIn_stock() {
        return in_stock;
    }

    public void setIn_stock(int in_stock) {
        this.in_stock = in_stock;
    }

    public int getLow_stock() {
        return low_stock;
    }

    public void setLow_stock(int low_stock) {
        this.low_stock = low_stock;
    }

    public int getCritical() {
        return critical;
    }

    public void setCritical(int critical) {
        this.critical = critical;
    }

    public int getOut_of_stock() {
        return out_of_stock;
    }

    public void setOut_of_stock(int out_of_stock) {
        this.out_of_stock = out_of_stock;
    }
}