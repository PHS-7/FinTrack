package controller;

import java.util.List;

import dao.TransacaoDAO;
import exceptions.EntradaInvalidaException;
import model.Transaction;
import repository.RepositorioGenerico;

/**
 * Regras de negócio do FinTrack. Valida os dados e delega a persistência ao DAO.
 */
public class FinTracker {

    private final TransacaoDAO dao;

    public FinTracker(TransacaoDAO dao) {
        this.dao = dao;
    }

    public void adicionarTransacao(Transaction t) {
        validar(t);
        dao.inserir(t);
    }

    public void atualizarTransacao(Transaction t) {
        validar(t);
        if (!dao.atualizar(t)) {
            throw new EntradaInvalidaException("Transação não encontrada.");
        }
    }

    public List<Transaction> listarTransacoes() {
        return dao.listar();
    }

    public boolean removerTransacao(int id) {
        return dao.remover(id);
    }

    public double calcularSaldoTotal() {
        return calcularSaldo(dao.listar());
    }

    public double totalReceitas() {
        return totalPor(true);
    }

    public double totalDespesas() {
        return totalPor(false);
    }

    private double totalPor(boolean receita) {
        RepositorioGenerico<Transaction> repo = new RepositorioGenerico<>();
        repo.adicionarTodos(dao.listar());
        List<Transaction> filtradas = repo.buscar(t -> t.isRevenue() == receita);
        return RepositorioGenerico.somarLista(filtradas, Transaction::getValue);
    }

    public static double calcularSaldo(List<? extends Transaction> transacoes) {
        return RepositorioGenerico.somarLista(transacoes, Transaction::getSignedValue);
    }

    private void validar(Transaction t) {
        if (t == null) {
            throw new EntradaInvalidaException("Transação não pode ser nula.");
        }
        if (t.getDescription() == null || t.getDescription().isBlank()) {
            throw new EntradaInvalidaException("A descrição é obrigatória.");
        }
        if (Double.isNaN(t.getValue()) || t.getValue() <= 0) {
            throw new EntradaInvalidaException("O valor deve ser maior que zero.");
        }
        if (t.getDate() == null) {
            throw new EntradaInvalidaException("A data é obrigatória.");
        }
    }
}
