package controller;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import model.Transaction;

public class FinTracker {

    private final ArrayList<Transaction> transactions;

    public FinTracker() {
        this.transactions = new ArrayList<>();
    }

    public void adicionarTransacao(Transaction transaction) {
        transactions.add(transaction);
    }

    public List<Transaction> listarTransacoes() {
        return Collections.unmodifiableList(transactions);
    }

    public boolean removerTransacao(int indice) {
        if (indice < 0 || indice >= transactions.size()) {
            return false;
        }
        transactions.remove(indice);
        return true;
    }

    public double calcularSaldoTotal() {
        double total = 0.0;

        for (Transaction transaction : transactions) {
            if (transaction.isRevenue()) {
                total += transaction.getValue();
            } else {
                total -= transaction.getValue();
            }
        }

        return total;
    }

    public void addTransaction(Transaction transaction) {
        adicionarTransacao(transaction);
    }

    public List<Transaction> listTransaction() {
        return listarTransacoes();
    }

    public boolean removeTransaction(int indice) {
        return removerTransacao(indice);
    }

    public double calculeTotalBalance() {
        return calcularSaldoTotal();
    }
}