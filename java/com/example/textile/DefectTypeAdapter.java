package com.example.textile;

import android.content.Context;
import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class DefectTypeAdapter extends RecyclerView.Adapter<DefectTypeAdapter.ViewHolder> {

    private final List<DefectType> defectTypes;
    private final Context context;

    public DefectTypeAdapter(Context context, List<DefectType> defectTypes) {
        this.context = context;
        this.defectTypes = defectTypes;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_defect_type, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        DefectType defectType = defectTypes.get(position);

        holder.defectIcon.setImageResource(defectType.getIconResId());
        holder.defectName.setText(defectType.getName());
        holder.defectCount.setText(defectType.getDetectedCount() + " detected");
        holder.defectPercentage.setText(defectType.getPercentage() + "%");
        holder.defectProgress.setProgress(defectType.getPercentage());
        holder.defectProgress.setProgressTintList(ColorStateList.valueOf(ContextCompat.getColor(context, defectType.getColorResId())));

    }

    @Override
    public int getItemCount() {
        return defectTypes.size();
    }

    public void updateData(List<DefectType> newDefectTypes) {
        this.defectTypes.clear();
        this.defectTypes.addAll(newDefectTypes);
        notifyDataSetChanged();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView defectIcon;
        TextView defectName;
        TextView defectCount;
        TextView defectPercentage;
        ProgressBar defectProgress;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            defectIcon = itemView.findViewById(R.id.defect_icon);
            defectName = itemView.findViewById(R.id.defect_name);
            defectCount = itemView.findViewById(R.id.defect_count);
            defectPercentage = itemView.findViewById(R.id.defect_percentage);
            defectProgress = itemView.findViewById(R.id.defect_progress);
        }
    }
}