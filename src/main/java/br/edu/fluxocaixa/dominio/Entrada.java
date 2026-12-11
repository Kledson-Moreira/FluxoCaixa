
package br.edu.fluxocaixa.dominio;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Entrada extends Lancamento {

    public Entrada(long id, String descricao, BigDecimal valor,
                   LocalDate data, Categoria categoria) {

        super(id, descricao, valor, data, categoria);
    }

    @Override
    public TipoLancamento getTipo() {
        return TipoLancamento.ENTRADA;
    }

}
