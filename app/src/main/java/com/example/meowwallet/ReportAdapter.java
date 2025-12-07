package com.example.meowwallet;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;

public class ReportAdapter extends RecyclerView.Adapter<ReportAdapter.ReportViewHolder> {

    Context context;
    ArrayList<CategoryStat> list;

    public ReportAdapter(Context context, ArrayList<CategoryStat> list) {
        this.context = context;
        this.list = list;
    }

    @NonNull
    @Override
    public ReportViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_report_detail, parent, false);
        return new ReportViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ReportViewHolder holder, int position) {
        CategoryStat item = list.get(position);
        holder.tvName.setText(item.getName());
        holder.tvAmount.setText(String.format("%,.0f VND", item.getAmount()));
        holder.tvPercent.setText(String.format("%.1f%%", item.getPercentage()));

        // Đặt màu cho chấm tròn giống màu biểu đồ
        holder.viewColor.setBackgroundColor(item.getColor());
    }

    @Override
    public int getItemCount() { return list.size(); }

    public static class ReportViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvAmount, tvPercent;
        View viewColor;

        public ReportViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvCategoryName);
            tvAmount = itemView.findViewById(R.id.tvCategoryAmount);
            tvPercent = itemView.findViewById(R.id.tvCategoryPercent);
            viewColor = itemView.findViewById(R.id.viewColorStatus);
        }
    }
}