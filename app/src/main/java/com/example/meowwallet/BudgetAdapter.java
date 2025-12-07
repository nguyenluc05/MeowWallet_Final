package com.example.meowwallet;

import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;

public class BudgetAdapter extends RecyclerView.Adapter<BudgetAdapter.ViewHolder> {

    Context context;
    ArrayList<Budget> list;

    public BudgetAdapter(Context context, ArrayList<Budget> list) {
        this.context = context;
        this.list = list;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_budget, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Budget item = list.get(position);
        holder.tvName.setText(item.getName());
        holder.tvLimit.setText(String.format("Limit: %,.0f VND", item.getLimitAmount()));

        double spent = item.getSpentAmount();
        double limit = item.getLimitAmount();

        // Tính % để hiện lên thanh Bar
        int progress = (int) ((spent / limit) * 100);
        holder.progressBar.setProgress(progress);

        // Logic màu sắc và chữ
        if (spent > limit) {
            // Vượt quá -> Đỏ
            double over = spent - limit;
            holder.tvStatus.setText(String.format("Overspent: %,.0f", over));
            holder.tvStatus.setTextColor(Color.parseColor("#E53935")); // Đỏ
            holder.progressBar.setProgressTintList(ColorStateList.valueOf(Color.parseColor("#E53935")));
        } else {
            // Còn lại -> Xanh
            double remain = limit - spent;
            holder.tvStatus.setText(String.format("Remaining: %,.0f", remain));
            holder.tvStatus.setTextColor(Color.parseColor("#4CAF50")); // Xanh
            holder.progressBar.setProgressTintList(ColorStateList.valueOf(Color.parseColor("#4CAF50")));
        }

        // Sự kiện sửa
        holder.btnEdit.setOnClickListener(v -> {
            Intent intent = new Intent(context, EditBudgetActivity.class);
            intent.putExtra("budget_item", item); // Truyền object sang màn hình sửa
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() { return list.size(); }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvLimit, tvStatus;
        ProgressBar progressBar;
        ImageView btnEdit;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvItemName);
            tvLimit = itemView.findViewById(R.id.tvItemLimit);
            tvStatus = itemView.findViewById(R.id.tvItemStatus);
            progressBar = itemView.findViewById(R.id.progressBar);
            btnEdit = itemView.findViewById(R.id.btnEditItem);
        }
    }
}