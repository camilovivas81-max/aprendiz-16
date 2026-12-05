package co.sena.adso.simulador.dto;

import com.fasterxml.jackson.annotation.JsonAlias;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class UtilidadRequest {

    private String rutaProveedor;
    private List<BigDecimal> valores;
    private BigDecimal objetivo;

    @JsonAlias({"utilidad", "montoTotal"})
    private BigDecimal utilidad;

    private Map<String, BigDecimal> aportes;

    public String getRutaProveedor() {
        return rutaProveedor;
    }

    public void setRutaProveedor(String rutaProveedor) {
        this.rutaProveedor = rutaProveedor;
    }

    public List<BigDecimal> getValores() {
        if (valores != null && !valores.isEmpty()) {
            return valores;
        }
        if (aportes != null && !aportes.isEmpty()) {
            return new ArrayList<>(aportes.values());
        }
        return valores;
    }

    public void setValores(List<BigDecimal> valores) {
        this.valores = valores;
    }

    public BigDecimal getObjetivo() {
        if (objetivo != null) {
            return objetivo;
        }
        return utilidad;
    }

    public void setObjetivo(BigDecimal objetivo) {
        this.objetivo = objetivo;
    }

    public BigDecimal getUtilidad() {
        return utilidad;
    }

    public void setUtilidad(BigDecimal utilidad) {
        this.utilidad = utilidad;
    }

    public Map<String, BigDecimal> getAportes() {
        return aportes;
    }

    public void setAportes(Map<String, BigDecimal> aportes) {
        this.aportes = aportes;
    }
}