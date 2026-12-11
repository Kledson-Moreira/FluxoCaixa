
package br.edu.fluxocaixa;

import br.edu.fluxocaixa.dominio.Categoria;
import br.edu.fluxocaixa.dominio.Lancamento;
import br.edu.fluxocaixa.dominio.TipoLancamento;
import br.edu.fluxocaixa.excecao.PersistenciaException;
import br.edu.fluxocaixa.relatorio.RelatorioFinanceiro;
import br.edu.fluxocaixa.repositorio.sqlite.ConexaoFactory;
import br.edu.fluxocaixa.repositorio.sqlite.InicializadorBanco;
import br.edu.fluxocaixa.repositorio.sqlite.CategoriaRepositorioSQLite;
import br.edu.fluxocaixa.repositorio.sqlite.LancamentoRepositorioSQLite;
import br.edu.fluxocaixa.servico.CategoriaServico;
import br.edu.fluxocaixa.servico.LancamentoServico;
import br.edu.fluxocaixa.ui.MenuPrincipal;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.List;
import java.text.NumberFormat;
import java.util.Locale;

public class Main {

    private static final DateTimeFormatter FORMATO_DATA =
            DateTimeFormatter.ofPattern("dd/MM/uuuu")
                    .withResolverStyle(ResolverStyle.STRICT);

    public static void main(String[] args) {

        System.setOut(new java.io.PrintStream(
                System.out,
                true,
                java.nio.charset.StandardCharsets.UTF_8
        ));

        ConexaoFactory conexaoFactory = new ConexaoFactory();

        try {
            InicializadorBanco inicializador =
                    new InicializadorBanco(conexaoFactory);

            inicializador.inicializar();

            CategoriaRepositorioSQLite categoriaRepositorio =
                    new CategoriaRepositorioSQLite(conexaoFactory);

            LancamentoRepositorioSQLite lancamentoRepositorio =
                    new LancamentoRepositorioSQLite(conexaoFactory);

            CategoriaServico categoriaServico =
                    new CategoriaServico(categoriaRepositorio);

            LancamentoServico lancamentoServico =
                    new LancamentoServico(
                            lancamentoRepositorio,
                            categoriaRepositorio
                    );

            MenuPrincipal menu = new MenuPrincipal();

            int opcao;

            do {
                opcao = menu.exibirMenu();

                try {
                    switch (opcao) {

                        case 1:
                            System.out.println("\n--- CADASTRO DE CATEGORIA ---");

                            String nome = menu.lerTexto(
                                    "Digite o nome da categoria: "
                            );

                            categoriaServico.cadastrar(nome);

                            System.out.println(
                                    "Categoria cadastrada com sucesso!"
                            );
                            break;

                        case 2:
                            cadastrarLancamento(
                                    menu,
                                    categoriaServico,
                                    lancamentoServico,
                                    TipoLancamento.ENTRADA
                            );
                            break;

                        case 3:
                            cadastrarLancamento(
                                    menu,
                                    categoriaServico,
                                    lancamentoServico,
                                    TipoLancamento.SAIDA
                            );
                            break;

                        case 4:
                            listarLancamentos(lancamentoServico);
                            break;

                        case 5:
                            consultarRelatorio(
                                    menu,
                                    lancamentoServico
                            );
                            break;

                        case 6:
                            consultarSaldoAtual(lancamentoServico);
                            break;

                        case 7:
                            consultarRelatorioPorCategoria(
                                    lancamentoServico
                            );
                            break;

                        case 8:
                            editarLancamento(
                                    menu,
                                    categoriaServico,
                                    lancamentoServico
                            );
                            break;

                        case 9:
                            excluirCategoria(menu, categoriaServico);
                            break;

                        case 10:
                            excluirLancamento(
                                    menu,
                                    lancamentoServico
                            );
                            break;

                        case 0:
                            System.out.println(
                                    "Encerrando o FluxoCaixa..."
                            );
                            break;

                        default:
                            System.out.println("Opção inválida!");
                    }

                } catch (DateTimeParseException e) {
                    System.out.println(
                            "Erro: informe uma data válida no formato DD/MM/AAAA."
                    );

                } catch (IllegalArgumentException e) {
                    System.out.println("Erro: " + e.getMessage());
                }

                if (opcao != 0) {
                    menu.aguardar();
                }

            } while (opcao != 0);

            menu.fechar();

        } catch (PersistenciaException e) {
            System.out.println(
                    "Erro de persistência: " + e.getMessage()
            );
        }
    }

    private static void cadastrarLancamento(
            MenuPrincipal menu,
            CategoriaServico categoriaServico,
            LancamentoServico lancamentoServico,
            TipoLancamento tipo) {

        if (tipo == TipoLancamento.ENTRADA) {
            System.out.println("\n--- CADASTRO DE ENTRADA ---");
        } else {
            System.out.println("\n--- CADASTRO DE SAÍDA ---");
        }

        String descricao = menu.lerTexto(
                "Digite a descrição: "
        );

        String valorTexto = menu.lerTexto(
                "Digite o valor: "
        );

        BigDecimal valor = new BigDecimal(
                valorTexto.trim().replace(",", ".")
        );

        String dataTexto = menu.lerTexto(
                "Digite a data (DD/MM/AAAA): "
        );

        LocalDate data = LocalDate.parse(
                dataTexto,
                FORMATO_DATA
        );

        List<Categoria> categorias =
                categoriaServico.listarTodas();

        if (categorias.isEmpty()) {
            throw new IllegalArgumentException(
                    "Cadastre uma categoria antes de registrar lançamentos."
            );
        }

        System.out.println("\nCategorias disponíveis:");

        for (Categoria categoria : categorias) {
            System.out.println(
                    categoria.getId() + " - " + categoria.getNome()
            );
        }

        String categoriaTexto = menu.lerTexto(
                "\nDigite o número da categoria: "
        );

        long categoriaId = Long.parseLong(
                categoriaTexto.trim()
        );

        lancamentoServico.cadastrar(
                descricao,
                valor,
                data,
                categoriaId,
                tipo
        );

        System.out.println(
                "\nLançamento cadastrado com sucesso!"
        );
    }

    private static void editarLancamento(
            MenuPrincipal menu,
            CategoriaServico categoriaServico,
            LancamentoServico lancamentoServico) {

        System.out.println("\n--- EDIÇÃO DE LANÇAMENTO ---");

        List<Lancamento> lancamentos =
                lancamentoServico.listarTodos();

        if (lancamentos.isEmpty()) {
            System.out.println("Nenhum lançamento cadastrado.");
            return;
        }

        listarLancamentos(lancamentoServico);

        String idTexto = menu.lerTexto(
                "\nDigite o ID do lançamento que deseja editar: "
        );

        long id = Long.parseLong(idTexto.trim());

        Lancamento selecionado = lancamentos.stream()
                .filter(l -> l.getId() == id)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "Lançamento não encontrado."
                ));

        System.out.println("\nInforme os novos dados:");

        String descricao = menu.lerTexto(
                "Nova descrição: "
        );

        String valorTexto = menu.lerTexto(
                "Novo valor: "
        );

        BigDecimal valor = new BigDecimal(
                valorTexto.trim().replace(",", ".")
        );

        String dataTexto = menu.lerTexto(
                "Nova data (DD/MM/AAAA): "
        );

        LocalDate data = LocalDate.parse(
                dataTexto,
                FORMATO_DATA
        );

        List<Categoria> categorias =
                categoriaServico.listarTodas();

        System.out.println("\nCategorias disponíveis:");

        for (Categoria categoria : categorias) {
            System.out.println(
                    categoria.getId() + " - " + categoria.getNome()
            );
        }

        String categoriaTexto = menu.lerTexto(
                "Novo número da categoria: "
        );

        long categoriaId = Long.parseLong(
                categoriaTexto.trim()
        );

        lancamentoServico.editar(
                id,
                descricao,
                valor,
                data,
                categoriaId,
                selecionado.getTipo()
        );

        System.out.println(
                "\nLançamento atualizado com sucesso!"
        );
    }

    private static void excluirCategoria(
            MenuPrincipal menu,
            CategoriaServico categoriaServico) {

        System.out.println("\n--- EXCLUSÃO DE CATEGORIA ---");

        List<Categoria> categorias =
                categoriaServico.listarTodas();

        if (categorias.isEmpty()) {
            System.out.println("Nenhuma categoria cadastrada.");
            return;
        }

        System.out.println("\nCategorias cadastradas:");

        for (Categoria categoria : categorias) {
            System.out.println(
                    categoria.getId() + " - " + categoria.getNome()
            );
        }

        String idTexto = menu.lerTexto(
                "\nDigite o ID da categoria que deseja excluir: "
        );

        long id = Long.parseLong(idTexto.trim());

        Categoria selecionada = categorias.stream()
                .filter(c -> c.getId() == id)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "Categoria não encontrada."
                ));

        String confirmacao = menu.lerTexto(
                "Deseja realmente excluir a categoria "
                        + selecionada.getNome() + "? (S/N): "
        );

        if (!confirmacao.trim().equalsIgnoreCase("S")) {
            System.out.println("Exclusão cancelada.");
            return;
        }

        categoriaServico.excluir(id);

        System.out.println(
                "Categoria excluída com sucesso!"
        );
    }

    private static void excluirLancamento(
            MenuPrincipal menu,
            LancamentoServico lancamentoServico) {

        System.out.println("\n--- EXCLUSÃO DE LANÇAMENTO ---");

        List<Lancamento> lancamentos =
                lancamentoServico.listarTodos();

        if (lancamentos.isEmpty()) {
            System.out.println("Nenhum lançamento cadastrado.");
            return;
        }

        listarLancamentos(lancamentoServico);

        String idTexto = menu.lerTexto(
                "\nDigite o ID do lançamento que deseja excluir: "
        );

        long id = Long.parseLong(idTexto.trim());

        Lancamento selecionado = lancamentos.stream()
                .filter(l -> l.getId() == id)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "Lançamento não encontrado."
                ));

        NumberFormat formatoMoeda =
                NumberFormat.getCurrencyInstance(new Locale("pt", "BR"));

        System.out.println("\nLançamento selecionado:");
        System.out.println("--------------------------------");
        System.out.println("ID: " + selecionado.getId());
        System.out.println("Descrição: " + selecionado.getDescricao());
        System.out.println("Tipo: " + selecionado.getTipo());
        System.out.println("Valor: " +
                formatoMoeda.format(selecionado.getValor()));
        System.out.println("Categoria: " +
                selecionado.getCategoria().getNome());
        System.out.println("Data: " + selecionado.getData());
        System.out.println("--------------------------------");

        String confirmacao = menu.lerTexto(
                "Deseja realmente excluir este lançamento? (S/N): "
        );

        if (!confirmacao.trim().equalsIgnoreCase("S")) {
            System.out.println("Exclusão cancelada.");
            return;
        }

        lancamentoServico.excluir(id);

        System.out.println(
                "\nLançamento excluído com sucesso!"
        );
    }

    private static void listarLancamentos(
            LancamentoServico lancamentoServico) {

        System.out.println("\n--- LISTA DE LANÇAMENTOS ---");

        List<Lancamento> lancamentos =
                lancamentoServico.listarTodos();

        if (lancamentos.isEmpty()) {
            System.out.println("Nenhum lançamento cadastrado.");
            return;
        }

        NumberFormat formatoMoeda =
                NumberFormat.getCurrencyInstance(new Locale("pt", "BR"));

        for (Lancamento lancamento : lancamentos) {

            System.out.println("--------------------------------");
            System.out.println("ID: " + lancamento.getId());
            System.out.println("Descrição: " + lancamento.getDescricao());
            System.out.println("Tipo: " + lancamento.getTipo());
            System.out.println("Valor: "
                    + formatoMoeda.format(lancamento.getValor()));
            System.out.println(
                    "Categoria: " + lancamento.getCategoria().getNome()
            );
            System.out.println("Data: " + lancamento.getData());
        }

        System.out.println("--------------------------------");
        System.out.println(
                "Total de lançamentos: " + lancamentos.size()
        );
    }

    private static void consultarRelatorio(
            MenuPrincipal menu,
            LancamentoServico lancamentoServico) {

        System.out.println("\n--- RELATÓRIO FINANCEIRO ---");

        String dataInicialTexto = menu.lerTexto(
                "Digite a data inicial (DD/MM/AAAA): "
        );

        LocalDate dataInicial = LocalDate.parse(
                dataInicialTexto,
                FORMATO_DATA
        );

        String dataFinalTexto = menu.lerTexto(
                "Digite a data final (DD/MM/AAAA): "
        );

        LocalDate dataFinal = LocalDate.parse(
                dataFinalTexto,
                FORMATO_DATA
        );

        RelatorioFinanceiro relatorio =
                new RelatorioFinanceiro();

        relatorio.exibirResumo(
                lancamentoServico.listarTodos(),
                dataInicial,
                dataFinal
        );
    }

    private static void consultarSaldoAtual(
            LancamentoServico lancamentoServico) {

        BigDecimal saldo = lancamentoServico.consultarSaldoAtual();

        NumberFormat formatoMoeda =
                NumberFormat.getCurrencyInstance(new Locale("pt", "BR"));

        System.out.println("\n================================");
        System.out.println("          SALDO ATUAL");
        System.out.println("================================");
        System.out.println("Saldo disponível: "
                + formatoMoeda.format(saldo));
    }

    private static void consultarRelatorioPorCategoria(
            LancamentoServico lancamentoServico) {

        RelatorioFinanceiro relatorio =
                new RelatorioFinanceiro();

        relatorio.exibirPorCategoria(
                lancamentoServico.listarTodos()
        );
    }
}
