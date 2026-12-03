package co.sena.adso.simulador.dto;

import java.math.BigDecimal;
import java.util.List;

public class UtilidadRequest {

    private String rutaProveedor;
    private List<BigDecimal> valores;
    private BigDecimal objetivo;

    public UtilidadRequest() {
    }

    public String getRutaProveedor() {
        return rutaProveedor;
    }

    public void setRutaProveedor(String rutaProveedor) {
        this.rutaProveedor = rutaProveedor;
    }

    public List<BigDecimal> getValores() {
        return valores;
    }

    public void setValores(List<BigDecimal> valores) {
        this.valores = valores;
    }

    public BigDecimal getObjetivo() {
        return objetivo;
    }

    public void setObjetivo(BigDecimal objetivo) {
        this.objetivo = objetivo;
    }
}
