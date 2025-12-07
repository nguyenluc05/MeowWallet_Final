package com.example.meowwallet;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class TransactionHistoryAdapter extends RecyclerView.Adapter<TransactionHistoryAdapter.ViewHolder> {

    Context context;
    ArrayList<Expense> list;

    public TransactionHistoryAdapter(Context context, ArrayList<Expense> list) {
        this.context = context;
        this.list = list;
    }

    public void updateList(ArrayList<Expense> newList) {
        this.list = newList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_expense, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Expense expense = list.get(position);

        // 1. Hiển thị Note hoặc Type
        String title = (expense.getNote() == null || expense.getNote().isEmpty()) ? expense.getType() : expense.getNote();
        holder.tvType.setText(title);

        // 2. Xử lý Ngày giờ (Hiển thị: Sunday, 16 Nov - 14:30)
        try {
            // Định dạng gốc trong DB
            SimpleDateFormat dbFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.ENGLISH);
            Date date = dbFormat.parse(expense.getDate());

            // Định dạng muốn hiển thị đẹp
            SimpleDateFormat displayFormat = new SimpleDateFormat("EEEE, dd MMM • HH:mm", Locale.ENGLISH);
            holder.tvDate.setText(displayFormat.format(date));
        } catch (Exception e) {
            holder.tvDate.setText(expense.getDate()); // Fallback nếu lỗi
        }

        // 3. Xử lý Màu sắc & Dấu +/-
        if (expense.isIncome()) {
            holder.tvAmount.setText(String.format("+ %,.0f VND", expense.getAmount()));
            holder.tvAmount.setTextColor(Color.parseColor("#4CAF50")); // Màu Xanh lá
        } else {
            holder.tvAmount.setText(String.format("- %,.0f VND", expense.getAmount()));
            holder.tvAmount.setTextColor(Color.parseColor("#E53935")); // Màu Đỏ
        }
    }

    @Override
    public int getItemCount() { return list.size(); }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvType, tvDate, tvAmount;
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvType = itemView.findViewById(R.id.tvItemType);
            tvDate = itemView.findViewById(R.id.tvItemDate);
            tvAmount = itemView.findViewById(R.id.tvItemAmount);
        }
    }
}