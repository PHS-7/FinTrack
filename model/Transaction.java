package model;

import java.time.LocalDate;

public class Transaction {

    private String description;
    private double value;
    private boolean revenue;
    private LocalDate date;

    public Transaction() {
    }

    public Transaction(String description, double value, boolean revenue, LocalDate date) {
        this.description = description;
        this.value = value;
        this.revenue = revenue;
        this.date = date;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public double getValue() {
        return value;
    }

    public void setValue(double value) {
        this.value = value;
    }

    public boolean isRevenue() {
        return revenue;
    }

    public void setRevenue(boolean revenue) {
        this.revenue = revenue;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }
}