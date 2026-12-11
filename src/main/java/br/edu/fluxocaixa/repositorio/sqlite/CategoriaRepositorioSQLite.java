
package br.edu.fluxocaixa.repositorio.sqlite;

import br.edu.fluxocaixa.dominio.Categoria;
import br.edu.fluxocaixa.excecao.PersistenciaException;
import br.edu.fluxocaixa.repositorio.CategoriaRepositorio;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class CategoriaRepositorioSQLite implements CategoriaRepositorio {

    private final ConexaoFactory conexaoFactory;

    public CategoriaRepositorioSQLite(ConexaoFactory conexaoFactory) {
        this.conexaoFactory = conexaoFactory;
    }

    @Override
    public void salvar(Categoria categoria) {
        String sql = "INSERT INTO categoria (nome) VALUES (?)";

        try (
                Connection conexao = conexaoFactory.obterConexao();
                PreparedStatement statement = conexao.prepareStatement(sql)
        ) {
            statement.setString(1, categoria.getNome());
            statement.executeUpdate();

        } catch (SQLException e) {
            throw new PersistenciaException(
                    "Não foi possível salvar a categoria.", e
            );
        }
    }

    @Override
    public List<Categoria> listarTodos() {
        String sql = "SELECT id, nome FROM categoria ORDER BY nome";

        List<Categoria> categorias = new ArrayList<>();

        try (
                Connection conexao = conexaoFactory.obterConexao();
                PreparedStatement statement = conexao.prepareStatement(sql);
                ResultSet resultado = statement.executeQuery()
        ) {
            while (resultado.next()) {
                Categoria categoria = new Categoria(
                        resultado.getLong("id"),
                        resultado.getString("nome")
                );

                categorias.add(categoria);
            }

            return categorias;

        } catch (SQLException e) {
            throw new PersistenciaException(
                    "Não foi possível listar as categorias.", e
            );
        }
    }

    @Override
    public boolean existePorNome(String nome) {
        String sql = "SELECT COUNT(*) FROM categoria WHERE nome = ?";

        try (
                Connection conexao = conexaoFactory.obterConexao();
                PreparedStatement statement = conexao.prepareStatement(sql)
        ) {
            statement.setString(1, nome);

            try (ResultSet resultado = statement.executeQuery()) {
                return resultado.next() && resultado.getInt(1) > 0;
            }

        } catch (SQLException e) {
            throw new PersistenciaException(
                    "Não foi possível verificar a categoria.", e
            );
        }
    }

    @Override
    public boolean excluir(long id) {

        String verificarSql =
                "SELECT COUNT(*) FROM lancamento WHERE categoria_id = ?";

        String excluirSql =
                "DELETE FROM categoria WHERE id = ?";

        try (Connection conexao = conexaoFactory.obterConexao()) {

            try (PreparedStatement verificar =
                         conexao.prepareStatement(verificarSql)) {

                verificar.setLong(1, id);

                try (ResultSet resultado = verificar.executeQuery()) {
                    if (resultado.next() && resultado.getInt(1) > 0) {
                        return false;
                    }
                }
            }

            try (PreparedStatement excluir =
                         conexao.prepareStatement(excluirSql)) {

                excluir.setLong(1, id);

                return excluir.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            throw new PersistenciaException(
                    "Não foi possível excluir a categoria.", e
            );
        }
    }
}
