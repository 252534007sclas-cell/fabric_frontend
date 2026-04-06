package com.example.textile;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class DailyStatsAdapter extends RecyclerView.Adapter<DailyStatsAdapter.ViewHolder> {

    private final List<DailyStatistic> dailyStatistics;

    public DailyStatsAdapter(List<DailyStatistic> dailyStatistics) {
        this.dailyStatistics = dailyStatistics;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_daily_statistic, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        DailyStatistic statistic = dailyStatistics.get(position);
        holder.dateTextView.setText(statistic.getDate());
        int total = statistic.getDefects() + statistic.getNoDefects();
        holder.statsProgressBar.setMax(total);
        holder.statsProgressBar.setProgress(statistic.getNoDefects());
        holder.statsProgressBar.setSecondaryProgress(total);
    }

    @Override
    public int getItemCount() {
        return dailyStatistics.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView dateTextView;
        ProgressBar statsProgressBar;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            dateTextView = itemView.findViewById(R.id.date_text_view);
            statsProgressBar = itemView.findViewById(R.id.stats_progress_bar);
        }
    }
}