package dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Centraliza o acesso ao banco. Cada chamada a {@link #getConnection()} abre uma
 * nova conexão, que deve ser fechada por quem a usa (try-with-resources).
 */
public class Conexao {

    public static final String URL_ARQUIVO = "jdbc:sqlite:fintrack.db";

    private final String url;

    public Conexao(String url) {
        this.url = url;
    }

    public static Conexao padrao() {
        return new Conexao(URL_ARQUIVO);
    }

    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url);
    }
}
