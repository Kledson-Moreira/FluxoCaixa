
package br.edu.fluxocaixa.repositorio.sqlite;

import br.edu.fluxocaixa.excecao.PersistenciaException;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public class InicializadorBanco {

    private final ConexaoFactory conexaoFactory;

    public InicializadorBanco(ConexaoFactory conexaoFactory) {
        this.conexaoFactory = conexaoFactory;
    }

    public void inicializar() {

        String sqlCategoria = """
                CREATE TABLE IF NOT EXISTS categoria (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    nome TEXT NOT NULL COLLATE NOCASE UNIQUE
                );
                """;

        String sqlLancamento = """
                CREATE TABLE IF NOT EXISTS lancamento (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    descricao TEXT NOT NULL,
                    valor TEXT NOT NULL,
                    data TEXT NOT NULL,
                    tipo TEXT NOT NULL
                        CHECK (tipo IN ('ENTRADA', 'SAIDA')),
                    categoria_id INTEGER NOT NULL,
                    FOREIGN KEY (categoria_id)
                        REFERENCES categoria(id)
                );
                """;

        try (
                Connection conexao = conexaoFactory.obterConexao();
                Statement statement = conexao.createStatement()
        ) {

            statement.execute(sqlCategoria);
            statement.execute(sqlLancamento);

        } catch (SQLException e) {

            throw new PersistenciaException(
                    "Não foi possível inicializar o banco de dados.", e
            );
        }
    }
}
