package co.sena.adso.simulador.service;

import co.sena.adso.simulador.client.ProveedorClient;
import co.sena.adso.simulador.dto.UtilidadRequest;
import co.sena.adso.simulador.dto.UtilidadResponse;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class SimuladorUtilidadesService {

    private static final String RUTA_PROVEEDOR_POR_DEFECTO = "/api/proporciones";

    private final ProveedorClient proveedorClient;

    public SimuladorUtilidadesService(ProveedorClient proveedorClient) {
        this.proveedorClient = proveedorClient;
    }

    public UtilidadResponse ejecutarSimulacion(UtilidadRequest request) {
        validarSolicitud(request);

        String ruta = (request.getRutaProveedor() == null || request.getRutaProveedor().isBlank())
                ? RUTA_PROVEEDOR_POR_DEFECTO
                : request.getRutaProveedor().trim();

        return proveedorClient.consultarProveedor(ruta, request);
    }

    private void validarSolicitud(UtilidadRequest request) {
        if (request == null) {
            throw new SolicitudInvalidaException("La solicitud no puede ser nula.");
        }
        if (request.getRutaProveedor() != null
                && !request.getRutaProveedor().isBlank()
                && !request.getRutaProveedor().trim().startsWith("/")) {
            throw new SolicitudInvalidaException("La ruta del proveedor debe iniciar con '/'.");
        }
        List<BigDecimal> valoresEfectivos = request.getValores();
        if (valoresEfectivos == null || valoresEfectivos.isEmpty()) {
            throw new SolicitudInvalidaException("La lista de valores (o aportes) es obligatoria y no puede estar vacia.");
        }
        for (BigDecimal valor : valoresEfectivos) {
            if (valor == null) {
                throw new SolicitudInvalidaException("Ningun valor de la lista puede ser nulo.");
            }
        }
        BigDecimal objetivoEfectivo = request.getObjetivo();
        if (objetivoEfectivo != null && objetivoEfectivo.compareTo(BigDecimal.ZERO) < 0) {
            throw new SolicitudInvalidaException("El objetivo o utilidad no puede ser negativo.");
        }
    }

    public static class SolicitudInvalidaException extends RuntimeException {
        public SolicitudInvalidaException(String message) {
            super(message);
        }
    }
}