
package br.edu.fluxocaixa.servico;

import br.edu.fluxocaixa.dominio.Categoria;
import br.edu.fluxocaixa.repositorio.CategoriaRepositorio;

import java.util.List;

public class CategoriaServico {

    private final CategoriaRepositorio repositorio;

    public CategoriaServico(CategoriaRepositorio repositorio) {
        this.repositorio = repositorio;
    }

    public void cadastrar(String nome) {

        if (nome == null || nome.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "O nome da categoria não pode ficar vazio."
            );
        }

        nome = nome.trim();

        if (repositorio.existePorNome(nome)) {
            throw new IllegalArgumentException(
                    "Essa categoria já está cadastrada."
            );
        }

        Categoria categoria = new Categoria(0, nome);

        repositorio.salvar(categoria);
    }

    public List<Categoria> listarTodas() {
        return repositorio.listarTodos();
    }

    public void excluir(long id) {

        if (id <= 0) {
            throw new IllegalArgumentException(
                    "Informe um ID válido para excluir."
            );
        }

        boolean excluida = repositorio.excluir(id);

        if (!excluida) {
            throw new IllegalArgumentException(
                    "Categoria não encontrada ou possui lançamentos vinculados."
            );
        }
    }
}
