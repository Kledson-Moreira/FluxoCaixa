
package br.edu.fluxocaixa.repositorio.sqlite;

import br.edu.fluxocaixa.dominio.Categoria;
import br.edu.fluxocaixa.dominio.Entrada;
import br.edu.fluxocaixa.dominio.Lancamento;
import br.edu.fluxocaixa.dominio.Saida;
import br.edu.fluxocaixa.dominio.TipoLancamento;
import br.edu.fluxocaixa.excecao.PersistenciaException;
import br.edu.fluxocaixa.repositorio.LancamentoRepositorio;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class LancamentoRepositorioSQLite implements LancamentoRepositorio {

    private final ConexaoFactory conexaoFactory;

    public LancamentoRepositorioSQLite(ConexaoFactory conexaoFactory) {
        this.conexaoFactory = conexaoFactory;
    }

    @Override
    public void salvar(Lancamento lancamento) {

        String sql = """
            INSERT INTO lancamento
            (descricao, valor, data, tipo, categoria_id)
            VALUES (?, ?, ?, ?, ?)
            """;

        try (
                Connection conexao = conexaoFactory.obterConexao();
                PreparedStatement statement = conexao.prepareStatement(sql)
        ) {
            statement.setString(1, lancamento.getDescricao());
            statement.setString(2, lancamento.getValor().toString());
            statement.setString(3, lancamento.getData().toString());
            statement.setString(4, lancamento.getTipo().name());
            statement.setLong(5, lancamento.getCategoria().getId());

            statement.executeUpdate();

        } catch (SQLException e) {
            throw new PersistenciaException(
                    "Não foi possível salvar o lançamento.", e
            );
        }
    }

    @Override
    public void atualizar(Lancamento lancamento) {

        String sql = """
            UPDATE lancamento
            SET descricao = ?,
                valor = ?,
                data = ?,
                tipo = ?,
                categoria_id = ?
            WHERE id = ?
            """;

        try (
                Connection conexao = conexaoFactory.obterConexao();
                PreparedStatement statement = conexao.prepareStatement(sql)
        ) {
            statement.setString(1, lancamento.getDescricao());
            statement.setString(2, lancamento.getValor().toString());
            statement.setString(3, lancamento.getData().toString());
            statement.setString(4, lancamento.getTipo().name());
            statement.setLong(5, lancamento.getCategoria().getId());
            statement.setLong(6, lancamento.getId());

            int linhasAlteradas = statement.executeUpdate();

            if (linhasAlteradas == 0) {
                throw new PersistenciaException(
                        "Lançamento não encontrado para edição.",
                        new SQLException("Nenhum lançamento foi atualizado.")
                );
            }

        } catch (SQLException e) {
            throw new PersistenciaException(
                    "Não foi possível atualizar o lançamento.", e
            );
        }
    }

    @Override
    public void excluir(long id) {

        String sql = "DELETE FROM lancamento WHERE id = ?";

        try (
                Connection conexao = conexaoFactory.obterConexao();
                PreparedStatement statement = conexao.prepareStatement(sql)
        ) {
            statement.setLong(1, id);

            int linhasExcluidas = statement.executeUpdate();

            if (linhasExcluidas == 0) {
                throw new PersistenciaException(
                        "Lançamento não encontrado para exclusão.",
                        new SQLException("Nenhum lançamento foi excluído.")
                );
            }

        } catch (SQLException e) {
            throw new PersistenciaException(
                    "Não foi possível excluir o lançamento.", e
            );
        }
    }

    @Override
    public List<Lancamento> listarTodos() {

        String sql = """
            SELECT l.id, l.descricao, l.valor, l.data,
                   l.tipo, c.id AS categoria_id,
                   c.nome AS categoria_nome
            FROM lancamento l
            INNER JOIN categoria c ON l.categoria_id = c.id
            ORDER BY l.data DESC
            """;

        List<Lancamento> lancamentos = new ArrayList<>();

        try (
                Connection conexao = conexaoFactory.obterConexao();
                PreparedStatement statement = conexao.prepareStatement(sql);
                ResultSet resultado = statement.executeQuery()
        ) {
            while (resultado.next()) {

                Categoria categoria = new Categoria(
                        resultado.getLong("categoria_id"),
                        resultado.getString("categoria_nome")
                );

                long id = resultado.getLong("id");
                String descricao = resultado.getString("descricao");

                BigDecimal valor = new BigDecimal(
                        resultado.getString("valor")
                );

                LocalDate data = LocalDate.parse(
                        resultado.getString("data")
                );

                TipoLancamento tipo = TipoLancamento.valueOf(
                        resultado.getString("tipo")
                );

                Lancamento lancamento;

                if (tipo == TipoLancamento.ENTRADA) {
                    lancamento = new Entrada(
                            id, descricao, valor, data, categoria
                    );
                } else {
                    lancamento = new Saida(
                            id, descricao, valor, data, categoria
                    );
                }

                lancamentos.add(lancamento);
            }

            return lancamentos;

        } catch (SQLException e) {
            throw new PersistenciaException(
                    "Não foi possível listar os lançamentos.", e
            );
        }
    }
}
