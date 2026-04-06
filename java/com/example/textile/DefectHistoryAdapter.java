package com.example.textile;

import android.annotation.SuppressLint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class DefectHistoryAdapter extends RecyclerView.Adapter<DefectHistoryAdapter.ViewHolder> {

    private List<DefectHistoryItem> items;

    public DefectHistoryAdapter(List<DefectHistoryItem> items) {
        this.items = items;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_defect_history, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        DefectHistoryItem item = items.get(position);
        holder.statusIcon.setImageResource(item.getStatusIcon());
        holder.statusText.setText(item.getStatusText());
        holder.date.setText(item.getDate());
        holder.defects.setText("Defects: " + item.getDefects());
        holder.quality.setText("Quality: " + item.getQuality());
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    @SuppressLint("NotifyDataSetChanged")
    public void filterList(List<DefectHistoryItem> filteredList) {
        items = filteredList;
        notifyDataSetChanged();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView statusIcon;
        TextView statusText;
        TextView date;
        TextView defects;
        TextView quality;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            statusIcon = itemView.findViewById(R.id.item_status_icon);
            statusText = itemView.findViewById(R.id.item_status_text);
            date = itemView.findViewById(R.id.item_date);
            defects = itemView.findViewById(R.id.item_defects);
            quality = itemView.findViewById(R.id.item_quality);
        }
    }
}