package co.sena.adso.dto;

import java.math.BigDecimal;

public class NotaRequest {

    private BigDecimal valor;
    private BigDecimal peso;

    public BigDecimal getValor() {
        return valor;
    }

    public void setValor(BigDecimal valor) {
        this.valor = valor;
    }

    public BigDecimal getPeso() {
        return peso;
    }

    public void setPeso(BigDecimal peso) {
        this.peso = peso;
    }
}