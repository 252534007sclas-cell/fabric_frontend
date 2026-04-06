package com.example.textile;

import android.content.Context;
import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class QualityDistributionAdapter extends RecyclerView.Adapter<QualityDistributionAdapter.ViewHolder> {

    private final List<QualityDistribution> qualityDistributions;
    private final Context context;

    public QualityDistributionAdapter(Context context, List<QualityDistribution> qualityDistributions) {
        this.context = context;
        this.qualityDistributions = qualityDistributions;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_quality_distribution, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        QualityDistribution qualityDistribution = qualityDistributions.get(position);

        holder.qualityColor.setBackgroundColor(ContextCompat.getColor(context, qualityDistribution.getColorResId()));
        holder.qualityName.setText(qualityDistribution.getName());
        holder.qualityPercentage.setText(qualityDistribution.getPercentage() + "%");
        holder.qualityProgress.setProgress(qualityDistribution.getPercentage());
        holder.qualityProgress.setProgressTintList(ColorStateList.valueOf(ContextCompat.getColor(context, qualityDistribution.getColorResId())));
    }

    @Override
    public int getItemCount() {
        return qualityDistributions.size();
    }

    public void updateData(List<QualityDistribution> newQualityDistributions) {
        this.qualityDistributions.clear();
        this.qualityDistributions.addAll(newQualityDistributions);
        notifyDataSetChanged();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        View qualityColor;
        TextView qualityName;
        ProgressBar qualityProgress;
        TextView qualityPercentage;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            qualityColor = itemView.findViewById(R.id.quality_color);
            qualityName = itemView.findViewById(R.id.quality_name);
            qualityProgress = itemView.findViewById(R.id.quality_progress);
            qualityPercentage = itemView.findViewById(R.id.quality_percentage);
        }
    }
}