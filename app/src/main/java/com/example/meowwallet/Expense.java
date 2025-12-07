package com.example.meowwallet;

public class Expense {
    int id;
    double amount;
    String type;
    String date;
    String note;
    boolean isIncome;

    public Expense(int id, double amount, String type, String date, String note, boolean isIncome) {
        this.id = id;
        this.amount = amount;
        this.type = type;
        this.date = date;
        this.note = note;
        this.isIncome = isIncome;
    }

    public int getId() { return id; }
    public double getAmount() { return amount; }
    public String getType() { return type; }
    public String getDate() { return date; }
    public String getNote() { return note; }
    public boolean isIncome() { return isIncome; }
}