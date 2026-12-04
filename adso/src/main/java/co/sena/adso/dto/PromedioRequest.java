package co.sena.adso.dto;

import java.util.List;

public class PromedioRequest {

    private List<NotaRequest> notas;

    public List<NotaRequest> getNotas() {
        return notas;
    }

    public void setNotas(List<NotaRequest> notas) {
        this.notas = notas;
    }
}