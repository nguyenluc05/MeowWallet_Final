package com.example.meowwallet;

import java.io.Serializable;

// Implement Serializable để truyền dữ liệu giữa các màn hình
public class Budget implements Serializable {
    int id;
    String name;
    String category;
    double limitAmount;
    double spentAmount; // Số tiền thực tế đã chi (tính toán sau)
    String term;

    public Budget(int id, String name, String category, double limitAmount, String term) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.limitAmount = limitAmount;
        this.term = term;
        this.spentAmount = 0; // Mặc định là 0, sẽ set sau
    }

    // Getter & Setter
    public int getId() { return id; }
    public String getName() { return name; }
    public String getCategory() { return category; }
    public double getLimitAmount() { return limitAmount; }
    public String getTerm() { return term; }
    public double getSpentAmount() { return spentAmount; }
    public void setSpentAmount(double spentAmount) { this.spentAmount = spentAmount; }
}