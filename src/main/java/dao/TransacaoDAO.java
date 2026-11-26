package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

import exceptions.PersistenciaException;
import model.Transaction;
import model.TransacaoMensal;

public class TransacaoDAO {

    private static final Logger LOG = Logger.getLogger(TransacaoDAO.class.getName());

    private static final String CREATE_TABLE = """
            CREATE TABLE IF NOT EXISTS transacoes (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                descricao TEXT NOT NULL,
                valor REAL NOT NULL,
                data TEXT NOT NULL,
                receita INTEGER NOT NULL,
                mensal INTEGER NOT NULL DEFAULT 0
            )""";
    private static final String INSERT =
            "INSERT INTO transacoes (descricao, valor, data, receita, mensal) VALUES (?, ?, ?, ?, ?)";
    private static final String SELECT_ALL =
            "SELECT id, descricao, valor, data, receita, mensal FROM transacoes ORDER BY data, id";
    private static final String SELECT_BY_ID =
            "SELECT id, descricao, valor, data, receita, mensal FROM transacoes WHERE id = ?";
    private static final String UPDATE =
            "UPDATE transacoes SET descricao = ?, valor = ?, data = ?, receita = ?, mensal = ? WHERE id = ?";
    private static final String DELETE = "DELETE FROM transacoes WHERE id = ?";

    private final Conexao conexao;

    public TransacaoDAO(Conexao conexao) {
        this.conexao = conexao;
        criarTabela();
    }

    private void criarTabela() {
        try (Connection c = conexao.getConnection(); Statement st = c.createStatement()) {
            st.execute(CREATE_TABLE);
        } catch (SQLException e) {
            throw erro("Erro ao criar a tabela de transações", e);
        }
    }

    /** Insere a transação e preenche o id gerado pelo banco. */
    public void inserir(Transaction t) {
        try (Connection c = conexao.getConnection()) {
            inserir(c, t);
        } catch (SQLException e) {
            throw erro("Erro ao inserir transação", e);
        }
    }

    /**
     * Insere várias transações em uma única transação de banco: ou todas são
     * gravadas (commit) ou nenhuma é (rollback).
     */
    public void inserirTodas(Collection<? extends Transaction> transacoes) {
        try (Connection c = conexao.getConnection()) {
            c.setAutoCommit(false);
            try {
                for (Transaction t : transacoes) {
                    inserir(c, t);
                }
                c.commit();
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw erro("Erro ao inserir transações em lote (rollback executado)", e);
        }
    }

    private void inserir(Connection c, Transaction t) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(INSERT, Statement.RETURN_GENERATED_KEYS)) {
            preencher(ps, t);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    t.setId(keys.getInt(1));
                }
            }
        }
    }

    public List<Transaction> listar() {
        List<Transaction> lista = new ArrayList<>();
        try (Connection c = conexao.getConnection();
             PreparedStatement ps = c.prepareStatement(SELECT_ALL);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        } catch (SQLException e) {
            throw erro("Erro ao listar transações", e);
        }
        return lista;
    }

    /** @return a transação, ou {@code null} se o id não existir. */
    public Transaction buscarPorId(int id) {
        try (Connection c = conexao.getConnection(); PreparedStatement ps = c.prepareStatement(SELECT_BY_ID)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        } catch (SQLException e) {
            throw erro("Erro ao buscar transação", e);
        }
    }

    /** @return true se alguma linha foi atualizada. */
    public boolean atualizar(Transaction t) {
        try (Connection c = conexao.getConnection(); PreparedStatement ps = c.prepareStatement(UPDATE)) {
            preencher(ps, t);
            ps.setInt(6, t.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw erro("Erro ao atualizar transação", e);
        }
    }

    /** @return true se alguma linha foi removida. */
    public boolean remover(int id) {
        try (Connection c = conexao.getConnection(); PreparedStatement ps = c.prepareStatement(DELETE)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw erro("Erro ao remover transação", e);
        }
    }

    private void preencher(PreparedStatement ps, Transaction t) throws SQLException {
        ps.setString(1, t.getDescription());
        ps.setDouble(2, t.getValue());
        if (t.getDate() == null) {
            ps.setNull(3, Types.VARCHAR);
        } else {
            ps.setString(3, t.getDate().toString());
        }
        ps.setInt(4, t.isRevenue() ? 1 : 0);
        ps.setInt(5, t instanceof TransacaoMensal ? 1 : 0);
    }

    private Transaction mapear(ResultSet rs) throws SQLException {
        Transaction t = rs.getInt("mensal") == 1 ? new TransacaoMensal() : new Transaction();
        t.setId(rs.getInt("id"));
        t.setDescription(rs.getString("descricao"));
        t.setValue(rs.getDouble("valor"));
        t.setDate(LocalDate.parse(rs.getString("data")));
        t.setRevenue(rs.getInt("receita") == 1);
        return t;
    }

    private PersistenciaException erro(String mensagem, SQLException e) {
        LOG.log(Level.SEVERE, mensagem, e);
        return new PersistenciaException(mensagem, e);
    }
}
