
package br.edu.fluxocaixa.relatorio;

import br.edu.fluxocaixa.dominio.Lancamento;
import br.edu.fluxocaixa.dominio.TipoLancamento;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class RelatorioFinanceiro {

    public void exibirResumo(
            List<Lancamento> lancamentos,
            LocalDate dataInicial,
            LocalDate dataFinal) {

        if (dataInicial == null || dataFinal == null) {
            throw new IllegalArgumentException(
                    "Informe as datas do relatório."
            );
        }

        if (dataInicial.isAfter(dataFinal)) {
            throw new IllegalArgumentException(
                    "A data inicial não pode ser maior que a final."
            );
        }

        BigDecimal totalEntradas = BigDecimal.ZERO;
        BigDecimal totalSaidas = BigDecimal.ZERO;

        List<Lancamento> lancamentosDoPeriodo = new ArrayList<>();

        for (Lancamento lancamento : lancamentos) {

            LocalDate data = lancamento.getData();

            if (!data.isBefore(dataInicial)
                    && !data.isAfter(dataFinal)) {

                lancamentosDoPeriodo.add(lancamento);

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

        BigDecimal saldo = totalEntradas.subtract(totalSaidas);

        NumberFormat formatoMoeda =
                NumberFormat.getCurrencyInstance(
                        new Locale("pt", "BR")
                );

        DateTimeFormatter formatoData =
                DateTimeFormatter.ofPattern("dd/MM/yyyy");

        System.out.println("\n================================");
        System.out.println("       RELATÓRIO FINANCEIRO");
        System.out.println("================================");

        System.out.println("Período: "
                + dataInicial.format(formatoData)
                + " até "
                + dataFinal.format(formatoData));

        System.out.println("\n--- LANÇAMENTOS DO PERÍODO ---");

        if (lancamentosDoPeriodo.isEmpty()) {
            System.out.println(
                    "Nenhum lançamento encontrado nesse período."
            );
        } else {

            for (Lancamento lancamento : lancamentosDoPeriodo) {

                System.out.println("--------------------------------");
                System.out.println("ID: " + lancamento.getId());
                System.out.println(
                        "Descrição: " + lancamento.getDescricao()
                );
                System.out.println(
                        "Tipo: " + lancamento.getTipo()
                );
                System.out.println(
                        "Valor: "
                                + formatoMoeda.format(
                                lancamento.getValor()
                        )
                );
                System.out.println(
                        "Categoria: "
                                + lancamento.getCategoria().getNome()
                );
                System.out.println(
                        "Data: "
                                + lancamento.getData().format(formatoData)
                );
            }

            System.out.println("--------------------------------");
            System.out.println(
                    "Quantidade de lançamentos: "
                            + lancamentosDoPeriodo.size()
            );
        }

        System.out.println("\n--- RESUMO FINANCEIRO ---");

        System.out.println("Total de entradas: "
                + formatoMoeda.format(totalEntradas));

        System.out.println("Total de saídas: "
                + formatoMoeda.format(totalSaidas));

        System.out.println("Saldo do período: "
                + formatoMoeda.format(saldo));

        System.out.println("================================");
    }

    public void exibirPorCategoria(List<Lancamento> lancamentos) {

        Map<String, BigDecimal[]> totaisPorCategoria =
                new LinkedHashMap<>();

        for (Lancamento lancamento : lancamentos) {

            String nomeCategoria =
                    lancamento.getCategoria().getNome();

            if (!totaisPorCategoria.containsKey(nomeCategoria)) {

                BigDecimal[] valores = {
                        BigDecimal.ZERO,
                        BigDecimal.ZERO
                };

                totaisPorCategoria.put(nomeCategoria, valores);
            }

            BigDecimal[] totais =
                    totaisPorCategoria.get(nomeCategoria);

            if (lancamento.getTipo() == TipoLancamento.ENTRADA) {

                totais[0] = totais[0].add(
                        lancamento.getValor()
                );

            } else {

                totais[1] = totais[1].add(
                        lancamento.getValor()
                );
            }
        }

        NumberFormat formatoMoeda =
                NumberFormat.getCurrencyInstance(
                        new Locale("pt", "BR")
                );

        System.out.println("\n================================");
        System.out.println("    RELATÓRIO POR CATEGORIA");
        System.out.println("================================");

        if (totaisPorCategoria.isEmpty()) {
            System.out.println("Nenhum lançamento cadastrado.");
            return;
        }

        for (Map.Entry<String, BigDecimal[]> item
                : totaisPorCategoria.entrySet()) {

            String categoria = item.getKey();
            BigDecimal[] totais = item.getValue();

            BigDecimal entradas = totais[0];
            BigDecimal saidas = totais[1];
            BigDecimal saldo = entradas.subtract(saidas);

            System.out.println("\nCategoria: " + categoria);
            System.out.println("Total de entradas: "
                    + formatoMoeda.format(entradas));
            System.out.println("Total de saídas: "
                    + formatoMoeda.format(saidas));
            System.out.println("Saldo da categoria: "
                    + formatoMoeda.format(saldo));
            System.out.println("--------------------------------");
        }

        System.out.println("================================");
    }
}
