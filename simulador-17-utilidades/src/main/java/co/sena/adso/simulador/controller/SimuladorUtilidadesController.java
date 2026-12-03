package co.sena.adso.simulador.controller;

import co.sena.adso.simulador.dto.UtilidadRequest;
import co.sena.adso.simulador.dto.UtilidadResponse;
import co.sena.adso.simulador.service.SimuladorUtilidadesService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/simulador")
public class SimuladorUtilidadesController {

    private final SimuladorUtilidadesService service;

    public SimuladorUtilidadesController(SimuladorUtilidadesService service) {
        this.service = service;
    }

    @PostMapping("/ejecutar")
    public ResponseEntity<UtilidadResponse> ejecutar(@RequestBody UtilidadRequest request) {
        return ResponseEntity.ok(service.ejecutarSimulacion(request));
    }
}