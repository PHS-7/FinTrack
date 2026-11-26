package model;

import java.time.LocalDate;

public class Transaction {

    private int id;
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

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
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

    /** Texto exibido na coluna "Tipo" da tabela. */
    public String getType() {
        return revenue ? "Receita" : "Despesa";
    }

    /** Valor com sinal: positivo para receita, negativo para despesa. */
    public double getSignedValue() {
        return revenue ? value : -value;
    }
}
