package co.sena.adso.simulador.dto;

import java.math.BigDecimal;
import java.util.List;

public class UtilidadResponse {

    private String estado;
    private BigDecimal resultado;
    private List<BigDecimal> proporciones;

    public UtilidadResponse() {
    }

    public UtilidadResponse(String estado, BigDecimal resultado, List<BigDecimal> proporciones) {
        this.estado = estado;
        this.resultado = resultado;
        this.proporciones = proporciones;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public BigDecimal getResultado() {
        return resultado;
    }

    public void setResultado(BigDecimal resultado) {
        this.resultado = resultado;
    }

    public List<BigDecimal> getProporciones() {
        return proporciones;
    }

    public void setProporciones(List<BigDecimal> proporciones) {
        this.proporciones = proporciones;
    }
}
