package co.sena.adso.dto;

import java.math.BigDecimal;
import java.util.List;

public class NotaNecesariaRequest {

    private List<NotaRequest> notas;
    private BigDecimal meta;

    public List<NotaRequest> getNotas() {
        return notas;
    }

    public void setNotas(List<NotaRequest> notas) {
        this.notas = notas;
    }

    public BigDecimal getMeta() {
        return meta;
    }

    public void setMeta(BigDecimal meta) {
        this.meta = meta;
    }
}