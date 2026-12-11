
package br.edu.fluxocaixa.servico;

import br.edu.fluxocaixa.dominio.Categoria;
import br.edu.fluxocaixa.dominio.Entrada;
import br.edu.fluxocaixa.dominio.Lancamento;
import br.edu.fluxocaixa.dominio.Saida;
import br.edu.fluxocaixa.dominio.TipoLancamento;
import br.edu.fluxocaixa.excecao.ValidacaoException;
import br.edu.fluxocaixa.repositorio.CategoriaRepositorio;
import br.edu.fluxocaixa.repositorio.LancamentoRepositorio;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class LancamentoServico {

    private final LancamentoRepositorio lancamentoRepositorio;
    private final CategoriaRepositorio categoriaRepositorio;

    public LancamentoServico(
            LancamentoRepositorio lancamentoRepositorio,
            CategoriaRepositorio categoriaRepositorio) {

        this.lancamentoRepositorio = lancamentoRepositorio;
        this.categoriaRepositorio = categoriaRepositorio;
    }

    public void cadastrar(
            String descricao,
            BigDecimal valor,
            LocalDate data,
            long categoriaId,
            TipoLancamento tipo) {

        validarDados(descricao, valor, data, tipo);

        descricao = descricao.trim();

        Categoria categoria = buscarCategoria(categoriaId);

        Lancamento lancamento = criarLancamento(
                0, descricao, valor, data, categoria, tipo
        );

        lancamentoRepositorio.salvar(lancamento);
    }

    public void editar(
            long id,
            String descricao,
            BigDecimal valor,
            LocalDate data,
            long categoriaId,
            TipoLancamento tipo) {

        if (id <= 0) {
            throw new ValidacaoException(
                    "Informe um ID válido para edição."
            );
        }

        validarDados(descricao, valor, data, tipo);

        descricao = descricao.trim();

        Categoria categoria = buscarCategoria(categoriaId);

        Lancamento lancamento = criarLancamento(
                id, descricao, valor, data, categoria, tipo
        );

        lancamentoRepositorio.atualizar(lancamento);
    }

    public void excluir(long id) {

        if (id <= 0) {
            throw new ValidacaoException(
                    "Informe um ID válido para exclusão."
            );
        }

        boolean existe = listarTodos().stream()
                .anyMatch(l -> l.getId() == id);

        if (!existe) {
            throw new ValidacaoException(
                    "Lançamento não encontrado."
            );
        }

        lancamentoRepositorio.excluir(id);
    }

    private void validarDados(
            String descricao,
            BigDecimal valor,
            LocalDate data,
            TipoLancamento tipo) {

        if (descricao == null || descricao.trim().isEmpty()) {
            throw new ValidacaoException(
                    "A descrição não pode ficar vazia."
            );
        }

        if (descricao.trim().length() > 100) {
            throw new ValidacaoException(
                    "A descrição deve ter no máximo 100 caracteres."
            );
        }

        if (valor == null || valor.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ValidacaoException(
                    "O valor deve ser maior que zero."
            );
        }

        if (data == null) {
            throw new ValidacaoException(
                    "A data do lançamento é obrigatória."
            );
        }

        if (tipo == null) {
            throw new ValidacaoException(
                    "Informe o tipo do lançamento."
            );
        }
    }

    private Categoria buscarCategoria(long categoriaId) {

        List<Categoria> categorias =
                categoriaRepositorio.listarTodos();

        return categorias.stream()
                .filter(c -> c.getId() == categoriaId)
                .findFirst()
                .orElseThrow(() -> new ValidacaoException(
                        "Categoria não encontrada."
                ));
    }

    private Lancamento criarLancamento(
            long id,
            String descricao,
            BigDecimal valor,
            LocalDate data,
            Categoria categoria,
            TipoLancamento tipo) {

        if (tipo == TipoLancamento.ENTRADA) {
            return new Entrada(
                    id, descricao, valor, data, categoria
            );
        }

        return new Saida(
                id, descricao, valor, data, categoria
        );
    }

    public List<Lancamento> listarTodos() {
        return lancamentoRepositorio.listarTodos();
    }

    public BigDecimal consultarSaldoAtual() {

        List<Lancamento> lancamentos = listarTodos();

        BigDecimal totalEntradas = BigDecimal.ZERO;
        BigDecimal totalSaidas = BigDecimal.ZERO;

        LocalDate hoje = LocalDate.now();

        for (Lancamento lancamento : lancamentos) {

            if (!lancamento.getData().isAfter(hoje)) {

                if (lancamento.getTipo() == TipoLancamento.ENTRADA) {
                    totalEntradas = totalEntradas.add(
                            lancamento.getValor()
                    );
                } else {
                    totalSaidas = totalSaidas.add(
                            lancamento.getValor()
                    );
                }
            }
        }

        return totalEntradas.subtract(totalSaidas);
    }
}
