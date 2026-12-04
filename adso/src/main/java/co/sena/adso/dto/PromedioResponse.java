package co.sena.adso.dto;

import java.math.BigDecimal;

public class PromedioResponse {

    private BigDecimal promedio;

    public PromedioResponse(BigDecimal promedio) {
        this.promedio = promedio;
    }

    public BigDecimal getPromedio() {
        return promedio;
    }
}