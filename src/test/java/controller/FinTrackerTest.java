package controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import dao.Conexao;
import dao.TransacaoDAO;
import exceptions.EntradaInvalidaException;
import model.TransacaoMensal;
import model.Transaction;

class FinTrackerTest {

    private Connection keeper;
    private FinTracker finTracker;

    @BeforeEach
    void setUp() throws SQLException {
        Conexao conexao = new Conexao("jdbc:sqlite:file:fintracker_teste?mode=memory&cache=shared");
        keeper = conexao.getConnection();
        finTracker = new FinTracker(new TransacaoDAO(conexao));
    }

    @AfterEach
    void tearDown() throws SQLException {
        keeper.close();
    }

    @Test
    void saldoComecaZerado() {
        assertEquals(0.0, finTracker.calcularSaldoTotal());
    }

    @Test
    void saldoSomaReceitasEDescontaDespesas() {
        finTracker.adicionarTransacao(new Transaction("Salário", 3000, true, LocalDate.now()));
        finTracker.adicionarTransacao(new Transaction("Mercado", 450.50, false, LocalDate.now()));
        finTracker.adicionarTransacao(new TransacaoMensal("Aluguel", 900, false, LocalDate.now()));

        assertEquals(1649.50, finTracker.calcularSaldoTotal(), 0.0001);
        assertEquals(3000.0, finTracker.totalReceitas(), 0.0001);
        assertEquals(1350.50, finTracker.totalDespesas(), 0.0001);
    }

    @Test
    void calcularSaldoAceitaListaDeSubtipo() {
        List<TransacaoMensal> mensais = List.of(
                new TransacaoMensal("a", 100, true, LocalDate.now()),
                new TransacaoMensal("b", 30, false, LocalDate.now()));

        assertEquals(70.0, FinTracker.calcularSaldo(mensais), 0.0001);
    }

    @Test
    void removeTransacaoPorId() {
        Transaction t = new Transaction("a", 10, true, LocalDate.now());
        finTracker.adicionarTransacao(t);

        assertTrue(finTracker.removerTransacao(t.getId()));
        assertFalse(finTracker.removerTransacao(t.getId()));
        assertEquals(0, finTracker.listarTransacoes().size());
    }

    @Test
    void rejeitaDescricaoVazia() {
        Transaction t = new Transaction("  ", 10, true, LocalDate.now());
        assertThrows(EntradaInvalidaException.class, () -> finTracker.adicionarTransacao(t));
    }

    @Test
    void rejeitaValorZeroOuNegativo() {
        assertThrows(EntradaInvalidaException.class,
                () -> finTracker.adicionarTransacao(new Transaction("a", 0, true, LocalDate.now())));
        assertThrows(EntradaInvalidaException.class,
                () -> finTracker.adicionarTransacao(new Transaction("a", -5, true, LocalDate.now())));
    }

    @Test
    void rejeitaDataNulaENulo() {
        assertThrows(EntradaInvalidaException.class,
                () -> finTracker.adicionarTransacao(new Transaction("a", 1, true, null)));
        assertThrows(EntradaInvalidaException.class, () -> finTracker.adicionarTransacao(null));
    }

    @Test
    void atualizarTransacaoInexistenteFalha() {
        Transaction t = new Transaction("a", 1, true, LocalDate.now());
        t.setId(12345);
        assertThrows(EntradaInvalidaException.class, () -> finTracker.atualizarTransacao(t));
    }
}
