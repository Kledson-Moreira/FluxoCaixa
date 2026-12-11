
package br.edu.fluxocaixa.servico;

import br.edu.fluxocaixa.dominio.Categoria;
import br.edu.fluxocaixa.dominio.Entrada;
import br.edu.fluxocaixa.dominio.Lancamento;
import br.edu.fluxocaixa.dominio.TipoLancamento;
import br.edu.fluxocaixa.excecao.ValidacaoException;
import br.edu.fluxocaixa.repositorio.CategoriaRepositorio;
import br.edu.fluxocaixa.repositorio.LancamentoRepositorio;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class LancamentoServicoTest {

    private final LancamentoRepositorioFake lancamentoRepositorio =
            new LancamentoRepositorioFake();

    private final CategoriaRepositorioFake categoriaRepositorio =
            new CategoriaRepositorioFake();

    private final LancamentoServico servico =
            new LancamentoServico(
                    lancamentoRepositorio,
                    categoriaRepositorio
            );

    @Test
    void naoDeveCadastrarDescricaoVazia() {

        assertThrows(ValidacaoException.class, () ->
                servico.cadastrar(
                        "",
                        new BigDecimal("100"),
                        LocalDate.now(),
                        1,
                        TipoLancamento.ENTRADA
                )
        );
    }

    @Test
    void naoDeveCadastrarDescricaoMaiorQue100Caracteres() {

        String descricao = "A".repeat(101);

        assertThrows(ValidacaoException.class, () ->
                servico.cadastrar(
                        descricao,
                        new BigDecimal("100"),
                        LocalDate.now(),
                        1,
                        TipoLancamento.ENTRADA
                )
        );
    }

    @Test
    void naoDeveCadastrarValorZero() {

        assertThrows(ValidacaoException.class, () ->
                servico.cadastrar(
                        "Teste",
                        BigDecimal.ZERO,
                        LocalDate.now(),
                        1,
                        TipoLancamento.ENTRADA
                )
        );
    }

    @Test
    void naoDeveCadastrarValorNegativo() {

        assertThrows(ValidacaoException.class, () ->
                servico.cadastrar(
                        "Teste",
                        new BigDecimal("-100"),
                        LocalDate.now(),
                        1,
                        TipoLancamento.ENTRADA
                )
        );
    }

    @Test
    void naoDeveCadastrarDataNula() {

        assertThrows(ValidacaoException.class, () ->
                servico.cadastrar(
                        "Teste",
                        new BigDecimal("100"),
                        null,
                        1,
                        TipoLancamento.ENTRADA
                )
        );
    }

    @Test
    void deveCadastrarLancamentoValido() {

        servico.cadastrar(
                "Salário",
                new BigDecimal("2500"),
                LocalDate.now(),
                1,
                TipoLancamento.ENTRADA
        );

        assertNotNull(lancamentoRepositorio.lancamentoSalvo);

        assertEquals(
                "Salário",
                lancamentoRepositorio.lancamentoSalvo.getDescricao()
        );
    }

    @Test
    void deveEditarLancamentoValido() {

        servico.editar(
                1,
                "Salário atualizado",
                new BigDecimal("3000"),
                LocalDate.now(),
                1,
                TipoLancamento.ENTRADA
        );

        assertNotNull(lancamentoRepositorio.lancamentoSalvo);

        assertEquals(
                1,
                lancamentoRepositorio.lancamentoSalvo.getId()
        );

        assertEquals(
                "Salário atualizado",
                lancamentoRepositorio.lancamentoSalvo.getDescricao()
        );
    }

    @Test
    void naoDeveExcluirComIdInvalido() {

        assertThrows(ValidacaoException.class, () ->
                servico.excluir(0)
        );
    }

    @Test
    void naoDeveExcluirLancamentoInexistente() {

        assertThrows(ValidacaoException.class, () ->
                servico.excluir(99)
        );
    }

    @Test
    void deveExcluirLancamentoValido() {

        lancamentoRepositorio.lancamentos.add(
                new Entrada(
                        1,
                        "Salário",
                        new BigDecimal("2500"),
                        LocalDate.now(),
                        new Categoria(1, "Alimentação")
                )
        );

        servico.excluir(1);

        assertTrue(lancamentoRepositorio.lancamentos.isEmpty());
    }

    private static class LancamentoRepositorioFake
            implements LancamentoRepositorio {

        private Lancamento lancamentoSalvo;

        private final List<Lancamento> lancamentos =
                new ArrayList<>();

        @Override
        public void salvar(Lancamento lancamento) {
            this.lancamentoSalvo = lancamento;
            this.lancamentos.add(lancamento);
        }

        @Override
        public void atualizar(Lancamento lancamento) {
            this.lancamentoSalvo = lancamento;

            for (int i = 0; i < lancamentos.size(); i++) {
                if (lancamentos.get(i).getId() == lancamento.getId()) {
                    lancamentos.set(i, lancamento);
                    return;
                }
            }
        }

        @Override
        public void excluir(long id) {
            lancamentos.removeIf(
                    lancamento -> lancamento.getId() == id
            );
        }

        @Override
        public List<Lancamento> listarTodos() {
            return lancamentos;
        }
    }

    private static class CategoriaRepositorioFake
            implements CategoriaRepositorio {

        @Override
        public void salvar(Categoria categoria) {
        }

        @Override
        public List<Categoria> listarTodos() {

            List<Categoria> categorias = new ArrayList<>();

            categorias.add(
                    new Categoria(1, "Alimentação")
            );

            return categorias;
        }

        @Override
        public boolean existePorNome(String nome) {
            return false;
        }

        @Override
        public boolean excluir(long id) {
            return false;
        }
    }
}
