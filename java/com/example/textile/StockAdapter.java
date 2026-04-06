package com.example.textile;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class StockAdapter extends RecyclerView.Adapter<StockAdapter.ViewHolder> {

    private List<StockItem> stockItems;

    public StockAdapter(List<StockItem> stockItems) {
        this.stockItems = stockItems;
    }

    public void updateItems(List<StockItem> newItems) {
        this.stockItems = newItems;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_stock, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        StockItem stockItem = stockItems.get(position);
        holder.itemName.setText(stockItem.getName() != null ? stockItem.getName() : "");
        holder.itemSku.setText(stockItem.getSku() != null ? stockItem.getSku() : "");
        holder.itemCategory.setText(stockItem.getCategory() != null ? stockItem.getCategory() : "");
        holder.itemStock.setText("Stock: " + stockItem.getQuantity());
        holder.itemStatus.setText("Status: " + stockItem.getStatus());
    }

    @Override
    public int getItemCount() {
        return stockItems.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView itemName;
        TextView itemSku;
        TextView itemCategory;
        TextView itemStock;
        TextView itemStatus;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            itemName = itemView.findViewById(R.id.item_name);
            itemSku = itemView.findViewById(R.id.item_sku);
            itemCategory = itemView.findViewById(R.id.item_category);
            itemStock = itemView.findViewById(R.id.item_stock);
            itemStatus = itemView.findViewById(R.id.item_status);
        }
    }
}