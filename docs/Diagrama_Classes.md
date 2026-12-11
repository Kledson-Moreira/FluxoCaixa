# Diagrama de Classes — FluxoCaixa

O diagrama abaixo representa as principais classes e relações implementadas no projeto.

```mermaid
classDiagram
    class Main {
      +main(String[] args)
    }

    class MenuPrincipal {
      -Scanner scanner
      +exibirMenu() int
      +lerTexto(String) String
      +aguardar() void
      +fechar() void
    }

    class Lancamento {
      <<abstract>>
      -long id
      -String descricao
      -BigDecimal valor
      -LocalDate data
      -Categoria categoria
      -TipoLancamento tipo
    }

    class Entrada
    class Saida
    class Categoria {
      -long id
      -String nome
    }

    class TipoLancamento {
      <<enumeration>>
      ENTRADA
      SAIDA
    }

    class LancamentoServico {
      -LancamentoRepositorio lancamentoRepositorio
      -CategoriaRepositorio categoriaRepositorio
      +cadastrar(...)
      +editar(...)
      +excluir(long)
      +listarTodos()
      +consultarSaldoAtual()
    }

    class CategoriaServico {
      -CategoriaRepositorio repositorio
      +cadastrar(String)
      +listarTodas()
      +excluir(long)
    }

    class LancamentoRepositorio {
      <<interface>>
      +salvar(Lancamento)
      +atualizar(Lancamento)
      +excluir(long)
      +listarTodos()
    }

    class CategoriaRepositorio {
      <<interface>>
      +salvar(Categoria)
      +listarTodos()
      +existePorNome(String)
      +excluir(long)
    }

    class LancamentoRepositorioSQLite
    class CategoriaRepositorioSQLite
    class ConexaoFactory
    class InicializadorBanco
    class RelatorioFinanceiro
    class ValidacaoException
    class PersistenciaException

    Entrada --|> Lancamento
    Saida --|> Lancamento
    Lancamento --> Categoria
    Lancamento --> TipoLancamento

    Main --> MenuPrincipal
    Main --> LancamentoServico
    Main --> CategoriaServico
    Main --> ConexaoFactory
    Main --> InicializadorBanco
    Main --> LancamentoRepositorioSQLite
    Main --> CategoriaRepositorioSQLite

    LancamentoServico --> LancamentoRepositorio
    LancamentoServico --> CategoriaRepositorio
    CategoriaServico --> CategoriaRepositorio

    LancamentoRepositorioSQLite ..|> LancamentoRepositorio
    CategoriaRepositorioSQLite ..|> CategoriaRepositorio
    LancamentoRepositorioSQLite --> ConexaoFactory
    CategoriaRepositorioSQLite --> ConexaoFactory
    InicializadorBanco --> ConexaoFactory

    Main --> RelatorioFinanceiro
    LancamentoServico ..> ValidacaoException
    LancamentoRepositorioSQLite ..> PersistenciaException
    CategoriaRepositorioSQLite ..> PersistenciaException
```

## Leitura do diagrama

- `Entrada` e `Saida` especializam `Lancamento`.
- `Lancamento` mantém os dados comuns e se relaciona com `Categoria` e `TipoLancamento`.
- Os serviços dependem das interfaces de repositório, e não diretamente das classes SQLite.
- As classes de repositório SQLite implementam os contratos de persistência.
- `Main` realiza a montagem das dependências e inicia a aplicação.
