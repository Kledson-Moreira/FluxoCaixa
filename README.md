
# FluxoCaixa

Sistema de controle financeiro desenvolvido em Java, com interface de console e persistência em banco de dados SQLite utilizando JDBC.

## Objetivo

O FluxoCaixa permite registrar receitas e despesas, organizá-las por categorias e consultar informações financeiras, como saldo atual e relatórios.

## Tecnologias utilizadas

- Java: código compilado com compatibilidade para Java 17 (`maven.compiler.release=17`).
- Ambiente utilizado nos testes: Microsoft OpenJDK 25.0.2.
- Maven: gerenciamento do projeto e das dependências.
- SQLite: banco de dados local.
- JDBC: comunicação entre a aplicação e o banco de dados.
- JUnit 5: testes automatizados dos serviços.

## Como compilar

É necessário ter o JDK e o Maven instalados.

Na pasta raiz do projeto, execute:

```bash
mvn clean package
```

O comando compila o projeto e executa os testes configurados no Maven. No IntelliJ IDEA, também é possível executar as etapas `clean` e `package` pela janela Maven.

## Como executar

1. Abra o projeto no IntelliJ IDEA.
2. Aguarde o Maven carregar as dependências.
3. Localize `src/main/java/br/edu/fluxocaixa/Main.java`.
4. Execute a classe `Main`.

Na primeira execução, a aplicação inicializa o banco SQLite e cria as tabelas necessárias. Os dados ficam armazenados localmente e permanecem disponíveis nas próximas execuções.

## Funcionalidades

| Requisito | Funcionalidade | Situação |
|---|---|---|
| RF01 | Registrar entrada com descrição, valor, data e categoria | Implementado |
| RF02 | Registrar saída com descrição, valor, data e categoria | Implementado |
| RF03 | Listar lançamentos | Implementado |
| RF04 | Consultar saldo atual | Implementado |
| RF05 | Emitir relatório por período | Implementado |
| RF06 | Emitir relatório por categoria | Implementado |
| RF07 | Cadastrar e listar categorias | Implementado |
| RF08 | Editar lançamento existente | Implementado |
| RF09 | Excluir lançamento com confirmação | Implementado |
| RF10 | Exportar relatório para TXT ou CSV | Não implementado |

**Observação:** RF08, RF09 e RF10 são classificados como desejáveis no enunciado. A exclusão de categorias também foi acrescentada ao sistema, impedindo a exclusão quando existem lançamentos vinculados.

## Organização do código

O projeto está dividido em pacotes:

- `dominio`: entidades e tipos do negócio, como `Lancamento`, `Entrada`, `Saida`, `Categoria` e `TipoLancamento`.
- `servico`: regras de negócio e validações.
- `repositorio`: contratos de acesso aos dados.
- `repositorio.sqlite`: implementação dos repositórios com SQLite/JDBC.
- `relatorio`: geração e apresentação dos relatórios.
- `excecao`: exceções específicas da aplicação.
- `ui`: menu de interação pelo console.
- `Main.java`: inicialização e montagem dos objetos da aplicação.

## Regras e validações

Entre as validações implementadas estão:

- descrição obrigatória e limitada a 100 caracteres;
- valor maior que zero;
- data obrigatória e validada no formato `DD/MM/AAAA`;
- categoria informada deve existir;
- identificador válido para edição e exclusão;
- categoria vinculada a lançamentos não pode ser excluída;
- lançamentos com data futura são permitidos, mas não entram no saldo atual até a data do lançamento.

Os valores monetários são tratados com `BigDecimal`, e as datas com `LocalDate`.

## Testes

O projeto possui testes automatizados com JUnit 5 para validações de cadastro, edição e exclusão de lançamentos. Os testes utilizam repositórios falsos em memória para verificar as regras do serviço sem depender do banco SQLite.

## Banco de dados

O banco utilizado é SQLite. A aplicação inicializa as tabelas de categorias e lançamentos automaticamente. O arquivo do banco é local e deve ser gerado pela aplicação durante a execução; não é necessário entregar um banco previamente preenchido.

## Observações para entrega

- Não incluir a pasta `target/`.
- Não incluir um arquivo `.db` com dados de teste.
- Entregar o código-fonte e este README.
- O diagrama de classes e o relatório do projeto estão nos arquivos `Diagrama_Classes.md` e `Relatorio_Projeto.pdf`.
