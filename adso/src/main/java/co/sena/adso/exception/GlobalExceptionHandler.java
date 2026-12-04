package co.sena.adso.exception;

import co.sena.adso.dto.ErrorResponse;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> manejarErrorNegocio(
            IllegalArgumentException ex) {

        String mensajeCompleto = ex.getMessage();

        String codigo = "SOLICITUD_INVALIDA";
        String mensaje = mensajeCompleto;

        if (mensajeCompleto != null && mensajeCompleto.contains(":")) {

            String[] partes = mensajeCompleto.split(":", 2);

            codigo = partes[0];
            mensaje = partes[1].trim();
        }

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new ErrorResponse(codigo, mensaje));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> manejarJsonInvalido(
            HttpMessageNotReadableException ex) {

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new ErrorResponse(
                        "SOLICITUD_INVALIDA",
                        "El JSON enviado tiene campos obligatorios faltantes o tipos incorrectos."
                ));
    }
}