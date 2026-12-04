package co.sena.adso.dto;

import java.math.BigDecimal;

public class NotaNecesariaResponse {

    private BigDecimal notaNecesaria;
    private boolean posible;

    public NotaNecesariaResponse(BigDecimal notaNecesaria, boolean posible) {
        this.notaNecesaria = notaNecesaria;
        this.posible = posible;
    }

    public BigDecimal getNotaNecesaria() {
        return notaNecesaria;
    }

    public boolean isPosible() {
        return posible;
    }
}