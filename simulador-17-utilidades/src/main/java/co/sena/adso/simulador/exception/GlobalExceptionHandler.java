package co.sena.adso.simulador.exception;

import co.sena.adso.simulador.dto.ErrorSimuladorResponse;
import co.sena.adso.simulador.service.SimuladorUtilidadesService.SolicitudInvalidaException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClientResponseException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(SolicitudInvalidaException.class)
    public ResponseEntity<ErrorSimuladorResponse> handleSolicitudInvalida(SolicitudInvalidaException ex) {
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(new ErrorSimuladorResponse("SOLICITUD_INVALIDA", ex.getMessage()));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorSimuladorResponse> handleUnreadableBody(HttpMessageNotReadableException ex) {
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(new ErrorSimuladorResponse(
                        "SOLICITUD_INVALIDA",
                        "El cuerpo de la solicitud no tiene un formato JSON valido."
                ));
    }

    @ExceptionHandler(RestClientResponseException.class)
    public ResponseEntity<ErrorSimuladorResponse> handleProveedorResponseError(RestClientResponseException ex) {
        if (ex.getStatusCode().value() == 400) {
            String detalle = ex.getResponseBodyAsString();
            String mensaje = (detalle == null || detalle.isBlank())
                    ? "El proveedor rechazo los datos enviados."
                    : detalle.trim();
            return ResponseEntity
                    .status(HttpStatus.UNPROCESSABLE_ENTITY)
                    .body(new ErrorSimuladorResponse("DATOS_RECHAZADOS", mensaje));
        }

        return ResponseEntity
                .status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(new ErrorSimuladorResponse(
                        "PROVEEDOR_NO_DISPONIBLE",
                        "El proveedor respondio con error: " + ex.getStatusCode().value()
                ));
    }

    @ExceptionHandler(ResourceAccessException.class)
    public ResponseEntity<ErrorSimuladorResponse> handleProveedorUnavailable(ResourceAccessException ex) {
        return ResponseEntity
                .status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(new ErrorSimuladorResponse(
                        "PROVEEDOR_NO_DISPONIBLE",
                        "No se obtuvo respuesta del proveedor o se excedio el tiempo de espera de 2 segundos."
                ));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorSimuladorResponse> handleUnexpectedError(Exception ex) {
        return ResponseEntity
                .status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(new ErrorSimuladorResponse(
                        "PROVEEDOR_NO_DISPONIBLE",
                        "Error interno al comunicarse con el proveedor."
                ));
    }
}