package dao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import exceptions.PersistenciaException;
import model.TransacaoMensal;
import model.Transaction;

/**
 * Testa o DAO contra um SQLite em memória. O banco compartilhado vive enquanto
 * houver ao menos uma conexão aberta, por isso a conexão "keeper".
 */
class TransacaoDAOTest {

    private Connection keeper;
    private TransacaoDAO dao;

    @BeforeEach
    void setUp() throws SQLException {
        Conexao conexao = new Conexao("jdbc:sqlite:file:fintrack_teste?mode=memory&cache=shared");
        keeper = conexao.getConnection();
        dao = new TransacaoDAO(conexao);
    }

    @AfterEach
    void tearDown() throws SQLException {
        keeper.close();
    }

    @Test
    void insereEGeraId() {
        Transaction t = new Transaction("Salário", 3000.0, true, LocalDate.of(2025, 11, 5));
        dao.inserir(t);

        assertTrue(t.getId() > 0);
        Transaction lida = dao.buscarPorId(t.getId());
        assertNotNull(lida);
        assertEquals("Salário", lida.getDescription());
        assertEquals(3000.0, lida.getValue());
        assertTrue(lida.isRevenue());
        assertEquals(LocalDate.of(2025, 11, 5), lida.getDate());
    }

    @Test
    void preservaSeEhMensal() {
        Transaction t = new TransacaoMensal("Aluguel", 900.0, false, LocalDate.now());
        dao.inserir(t);

        assertTrue(dao.buscarPorId(t.getId()) instanceof TransacaoMensal);
    }

    @Test
    void listaTodas() {
        dao.inserir(new Transaction("a", 1, true, LocalDate.now()));
        dao.inserir(new Transaction("b", 2, false, LocalDate.now()));

        assertEquals(2, dao.listar().size());
    }

    @Test
    void atualiza() {
        Transaction t = new Transaction("Antes", 10, false, LocalDate.now());
        dao.inserir(t);

        t.setDescription("Depois");
        t.setValue(25);
        assertTrue(dao.atualizar(t));

        Transaction lida = dao.buscarPorId(t.getId());
        assertEquals("Depois", lida.getDescription());
        assertEquals(25.0, lida.getValue());
    }

    @Test
    void atualizarIdInexistenteRetornaFalse() {
        Transaction t = new Transaction("x", 1, true, LocalDate.now());
        t.setId(999);
        assertFalse(dao.atualizar(t));
    }

    @Test
    void removePorId() {
        Transaction t = new Transaction("a", 1, true, LocalDate.now());
        dao.inserir(t);

        assertTrue(dao.remover(t.getId()));
        assertNull(dao.buscarPorId(t.getId()));
        assertFalse(dao.remover(t.getId()));
    }

    @Test
    void textoComAspasNaoQuebraNemInjetaSql() {
        Transaction t = new Transaction("x'); DROP TABLE transacoes; --", 1, true, LocalDate.now());
        dao.inserir(t);

        assertEquals(1, dao.listar().size());
        assertEquals("x'); DROP TABLE transacoes; --", dao.listar().get(0).getDescription());
    }

    @Test
    void loteConfirmaTodasQuandoSucesso() {
        dao.inserirTodas(List.of(
                new Transaction("a", 1, true, LocalDate.now()),
                new TransacaoMensal("b", 2, false, LocalDate.now())));

        assertEquals(2, dao.listar().size());
    }

    @Test
    void loteFazRollbackQuandoUmaFalha() {
        Transaction ok = new Transaction("ok", 1, true, LocalDate.now());
        Transaction invalida = new Transaction(null, 1, true, LocalDate.now()); // descricao NOT NULL

        assertThrows(PersistenciaException.class, () -> dao.inserirTodas(List.of(ok, invalida)));
        assertEquals(0, dao.listar().size());
    }
}
