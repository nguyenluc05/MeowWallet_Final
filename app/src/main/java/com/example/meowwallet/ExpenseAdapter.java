package com.example.meowwallet;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;

public class ExpenseAdapter extends RecyclerView.Adapter<ExpenseAdapter.ExpenseViewHolder> {

    Context context;
    ArrayList<Expense> list;

    public ExpenseAdapter(Context context, ArrayList<Expense> list) {
        this.context = context;
        this.list = list;
    }

    @NonNull
    @Override
    public ExpenseViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_expense, parent, false);
        return new ExpenseViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ExpenseViewHolder holder, int position) {
        Expense expense = list.get(position);

        // 1. Hiển thị Note (nếu có) thay vì Type để chi tiết hơn
        String title = (expense.getNote() == null || expense.getNote().isEmpty()) ? expense.getType() : expense.getNote();
        holder.tvType.setText(title);

        // 2. Ngày tháng
        holder.tvDate.setText(expense.getDate());

        // 3. LOGIC MỚI: Check Income để đổi màu và dấu
        if (expense.isIncome()) {
            holder.tvAmount.setText(String.format("+ %,.0f VND", expense.getAmount()));
            holder.tvAmount.setTextColor(Color.parseColor("#4CAF50")); // Xanh lá
        } else {
            holder.tvAmount.setText(String.format("- %,.0f VND", expense.getAmount()));
            holder.tvAmount.setTextColor(Color.parseColor("#E53935")); // Đỏ
        }
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public static class ExpenseViewHolder extends RecyclerView.ViewHolder {
        TextView tvType, tvDate, tvAmount;

        public ExpenseViewHolder(@NonNull View itemView) {
            super(itemView);
            tvType = itemView.findViewById(R.id.tvItemType);
            tvDate = itemView.findViewById(R.id.tvItemDate);
            tvAmount = itemView.findViewById(R.id.tvItemAmount);
        }
    }
}