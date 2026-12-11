
package br.edu.fluxocaixa.dominio;

import java.math.BigDecimal;
import java.time.LocalDate;

public abstract class Lancamento {

    private long id;
    private String descricao;
    private BigDecimal valor;
    private LocalDate data;
    private Categoria categoria;

    public Lancamento(long id, String descricao, BigDecimal valor,
                      LocalDate data, Categoria categoria) {

        this.id = id;
        this.descricao = descricao;
        this.valor = valor;
        this.data = data;
        this.categoria = categoria;
    }

    public long getId() {
        return id;
    }

    public String getDescricao() {
        return descricao;
    }

    public BigDecimal getValor() {
        return valor;
    }

    public LocalDate getData() {
        return data;
    }

    public Categoria getCategoria() {
        return categoria;
    }

    public abstract TipoLancamento getTipo();

}
