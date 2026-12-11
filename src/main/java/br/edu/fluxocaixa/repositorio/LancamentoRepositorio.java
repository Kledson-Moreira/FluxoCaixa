
package br.edu.fluxocaixa.repositorio;

import br.edu.fluxocaixa.dominio.Lancamento;
import java.util.List;

public interface LancamentoRepositorio {

    void salvar(Lancamento lancamento);

    void atualizar(Lancamento lancamento);

    void excluir(long id);

    List<Lancamento> listarTodos();
}
