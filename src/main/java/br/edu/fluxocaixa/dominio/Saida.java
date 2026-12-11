
package br.edu.fluxocaixa.dominio;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Saida extends Lancamento {

    public Saida(long id, String descricao, BigDecimal valor,
                 LocalDate data, Categoria categoria) {

        super(id, descricao, valor, data, categoria);
    }

    @Override
    public TipoLancamento getTipo() {
        return TipoLancamento.SAIDA;
    }

}
