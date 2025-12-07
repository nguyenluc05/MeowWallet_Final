package com.example.meowwallet;

public class CategoryStat {
    String name;
    double amount;
    int color; // Màu sắc của miếng bánh trên biểu đồ
    float percentage; // Phần trăm (ví dụ 60.5)

    public CategoryStat(String name, double amount, int color) {
        this.name = name;
        this.amount = amount;
        this.color = color;
    }

    // Getter và Setter
    public String getName() { return name; }
    public double getAmount() { return amount; }
    public int getColor() { return color; }
    public float getPercentage() { return percentage; }
    public void setPercentage(float percentage) { this.percentage = percentage; }
}