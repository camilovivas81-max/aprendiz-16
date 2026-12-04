package co.sena.adso.controller;

import co.sena.adso.dto.*;
import co.sena.adso.service.PonderadoService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ponderado")
public class PonderadoController {

    private final PonderadoService ponderadoService;

    public PonderadoController(PonderadoService ponderadoService) {
        this.ponderadoService = ponderadoService;
    }

    @PostMapping("/promedio")
    public ResponseEntity<PromedioResponse> calcularPromedio(
            @RequestBody PromedioRequest request) {

        return ResponseEntity.ok(
                ponderadoService.calcularPromedio(request)
        );
    }

    @PostMapping("/nota-necesaria")
    public ResponseEntity<NotaNecesariaResponse> calcularNotaNecesaria(
            @RequestBody NotaNecesariaRequest request) {

        return ResponseEntity.ok(
                ponderadoService.calcularNotaNecesaria(request)
        );
    }
}