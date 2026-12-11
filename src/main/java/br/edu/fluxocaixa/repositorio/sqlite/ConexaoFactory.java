
package br.edu.fluxocaixa.repositorio.sqlite;

import br.edu.fluxocaixa.excecao.PersistenciaException;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class ConexaoFactory {

    private static final String URL = "jdbc:sqlite:fluxocaixa.db";

    public Connection obterConexao() {

        Connection conexao = null;

        try {

            conexao = DriverManager.getConnection(URL);

            try (Statement statement = conexao.createStatement()) {
                statement.execute("PRAGMA foreign_keys = ON");
            }

            return conexao;

        } catch (SQLException e) {

            if (conexao != null) {
                try {
                    conexao.close();
                } catch (SQLException erro) {
                    e.addSuppressed(erro);
                }
            }

            throw new PersistenciaException(
                    "Não foi possível conectar ao banco de dados.", e
            );
        }
    }
}
