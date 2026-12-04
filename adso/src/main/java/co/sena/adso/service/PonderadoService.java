package co.sena.adso.service;

import co.sena.adso.dto.NotaNecesariaRequest;
import co.sena.adso.dto.NotaNecesariaResponse;
import co.sena.adso.dto.NotaRequest;
import co.sena.adso.dto.PromedioRequest;
import co.sena.adso.dto.PromedioResponse;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.List;

@Service
public class PonderadoService {

    private static final BigDecimal CIEN = new BigDecimal("100");
    private static final BigDecimal CERO = BigDecimal.ZERO;
    private static final BigDecimal CINCO = new BigDecimal("5");

    // Calcular promedio ponderado
    public PromedioResponse calcularPromedio(PromedioRequest request) {

        if (request == null) {
            throw new IllegalArgumentException(
                    "SOLICITUD_INVALIDA: La solicitud no puede ser nula."
            );
        }

        validarLista(request.getNotas());

        BigDecimal sumaPesos = BigDecimal.ZERO;
        BigDecimal sumaPonderada = BigDecimal.ZERO;

        for (NotaRequest nota : request.getNotas()) {
            validarNota(nota.getValor());
            validarPeso(nota.getPeso());

            sumaPesos = sumaPesos.add(nota.getPeso(), MathContext.DECIMAL128);
            sumaPonderada = sumaPonderada.add(
                    nota.getValor().multiply(nota.getPeso(), MathContext.DECIMAL128),
                    MathContext.DECIMAL128
            );
        }

        if (sumaPesos.compareTo(CIEN) != 0) {
            throw new IllegalArgumentException(
                    "PESOS_INVALIDOS: Los pesos deben sumar exactamente 100."
            );
        }

        BigDecimal promedio = sumaPonderada
                .divide(CIEN, 2, RoundingMode.HALF_UP);

        return new PromedioResponse(promedio);
    }

    // Calcular nota necesaria
    public NotaNecesariaResponse calcularNotaNecesaria(NotaNecesariaRequest request) {

        if (request == null) {
            throw new IllegalArgumentException(
                    "SOLICITUD_INVALIDA: La solicitud no puede ser nula."
            );
        }

        validarLista(request.getNotas());
        validarNota(request.getMeta());

        BigDecimal sumaPesos = BigDecimal.ZERO;
        BigDecimal sumaPonderada = BigDecimal.ZERO;

        for (NotaRequest nota : request.getNotas()) {
            validarNota(nota.getValor());
            validarPeso(nota.getPeso());

            sumaPesos = sumaPesos.add(nota.getPeso(), MathContext.DECIMAL128);
            sumaPonderada = sumaPonderada.add(
                    nota.getValor().multiply(nota.getPeso(), MathContext.DECIMAL128),
                    MathContext.DECIMAL128
            );
        }

        if (sumaPesos.compareTo(CIEN) >= 0) {
            throw new IllegalArgumentException(
                    "PESOS_INVALIDOS: Los pesos deben sumar menos de 100."
            );
        }

        BigDecimal promedioActual = sumaPonderada.divide(CIEN, MathContext.DECIMAL128);
        BigDecimal diferenciaMeta = request.getMeta().subtract(promedioActual, MathContext.DECIMAL128);
        BigDecimal pesosRestantes = CIEN.subtract(sumaPesos, MathContext.DECIMAL128);

        BigDecimal notaNecesariaCruda = diferenciaMeta
                .multiply(CIEN, MathContext.DECIMAL128)
                .divide(pesosRestantes, MathContext.DECIMAL128);

        BigDecimal notaNecesaria;
        if (notaNecesariaCruda.compareTo(CERO) <= 0) {
            notaNecesaria = CERO.setScale(2, RoundingMode.CEILING);
        } else {
            notaNecesaria = notaNecesariaCruda.setScale(2, RoundingMode.CEILING);
        }

        boolean posible = notaNecesaria.compareTo(CINCO) <= 0;

        return new NotaNecesariaResponse(notaNecesaria, posible);
    }

    // Validar lista de notas
    private void validarLista(List<NotaRequest> notas) {

        if (notas == null || notas.isEmpty() || notas.size() > 20) {
            throw new IllegalArgumentException(
                    "SOLICITUD_INVALIDA: Debe enviar entre 1 y 20 notas."
            );
        }

        for (NotaRequest nota : notas) {
            if (nota == null || nota.getValor() == null || nota.getPeso() == null) {
                throw new IllegalArgumentException(
                        "SOLICITUD_INVALIDA: Todos los campos son obligatorios."
                );
            }
        }
    }

    // Validar valor de nota
    private void validarNota(BigDecimal valor) {

        if (valor == null || valor.compareTo(CERO) < 0
                || valor.compareTo(CINCO) > 0) {

            throw new IllegalArgumentException(
                    "NOTA_INVALIDA: Las notas deben estar entre 0 y 5."
            );
        }
    }

    // Validar peso
    private void validarPeso(BigDecimal peso) {

        if (peso == null || peso.compareTo(CERO) <= 0) {
            throw new IllegalArgumentException(
                    "PESOS_INVALIDOS: Los pesos deben ser mayores que cero."
            );
        }
    }
}