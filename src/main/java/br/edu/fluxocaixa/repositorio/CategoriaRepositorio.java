
package br.edu.fluxocaixa.repositorio;

import br.edu.fluxocaixa.dominio.Categoria;
import java.util.List;

public interface CategoriaRepositorio {

    void salvar(Categoria categoria);

    List<Categoria> listarTodos();

    boolean existePorNome(String nome);

    boolean excluir(long id);
}
