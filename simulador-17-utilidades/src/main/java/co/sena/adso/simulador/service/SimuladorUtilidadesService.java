package co.sena.adso.simulador.service;

import co.sena.adso.simulador.client.ProveedorClient;
import co.sena.adso.simulador.dto.UtilidadRequest;
import co.sena.adso.simulador.dto.UtilidadResponse;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
public class SimuladorUtilidadesService {

    private final ProveedorClient proveedorClient;

    public SimuladorUtilidadesService(ProveedorClient proveedorClient) {
        this.proveedorClient = proveedorClient;
    }

    public UtilidadResponse ejecutarSimulacion(UtilidadRequest request) {
        validarSolicitud(request);
        return proveedorClient.consultarProveedor(request.getRutaProveedor(), request);
    }

    private void validarSolicitud(UtilidadRequest request) {
        if (request == null) {
            throw new SolicitudInvalidaException("La solicitud no puede ser nula.");
        }
        if (request.getRutaProveedor() != null
                && !request.getRutaProveedor().isBlank()
                && !request.getRutaProveedor().startsWith("/")) {
            throw new SolicitudInvalidaException("La ruta del proveedor debe iniciar con '/'.");
        }
        if (request.getValores() == null || request.getValores().isEmpty()) {
            throw new SolicitudInvalidaException("La lista de valores es obligatoria y no puede estar vacia.");
        }
        for (BigDecimal valor : request.getValores()) {
            if (valor == null) {
                throw new SolicitudInvalidaException("Ningun valor de la lista puede ser nulo.");
            }
        }
        if (request.getObjetivo() != null && request.getObjetivo().compareTo(BigDecimal.ZERO) < 0) {
            throw new SolicitudInvalidaException("El objetivo no puede ser negativo.");
        }
    }

    public static class SolicitudInvalidaException extends RuntimeException {
        public SolicitudInvalidaException(String message) {
            super(message);
        }
    }
}