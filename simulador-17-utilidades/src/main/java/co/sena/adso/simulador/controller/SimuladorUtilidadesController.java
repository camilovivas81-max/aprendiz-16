package co.sena.adso.simulador.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClient;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/simulador")
public class SimuladorUtilidadesController {

    private final RestClient restClient;
    private final String proveedorUrl;

    public SimuladorUtilidadesController(
            RestClient.Builder builder,
            @Value("${proveedor.url:http://10.119.88.233:8081}") String proveedorUrl) {
        this.restClient = builder.build();
        this.proveedorUrl = proveedorUrl;
    }

    public record SolicitudEjecutar(
            String rutaProveedor,
            Number total,
            List<Number> partes
    ) {}

    @PostMapping("/ejecutar")
    public ResponseEntity<String> ejecutar(@RequestBody SolicitudEjecutar solicitud) {
        String ruta = (solicitud.rutaProveedor() == null || solicitud.rutaProveedor().isBlank())
                ? "/api/proporciones/reparto"
                : solicitud.rutaProveedor().trim();

        String baseUrl = proveedorUrl.endsWith("/")
                ? proveedorUrl.substring(0, proveedorUrl.length() - 1)
                : proveedorUrl;
        String rutaNormalizada = ruta.startsWith("/") ? ruta : "/" + ruta;
        String urlCompleta = baseUrl + rutaNormalizada;

        Map<String, Object> cuerpoProveedor = new LinkedHashMap<>();
        cuerpoProveedor.put("total", solicitud.total());
        cuerpoProveedor.put("valores", solicitud.partes());
        cuerpoProveedor.put("aportes", solicitud.partes());
        cuerpoProveedor.put("partes", solicitud.partes());

        return restClient.post()
                .uri(urlCompleta)
                .contentType(MediaType.APPLICATION_JSON)
                .body(cuerpoProveedor)
                .exchange((req, res) -> {
                    HttpStatusCode status = res.getStatusCode();
                    String respuestaTexto = res.getBody() != null
                            ? new String(res.getBody().readAllBytes())
                            : "";
                    return ResponseEntity.status(status)
                            .contentType(MediaType.APPLICATION_JSON)
                            .body(respuestaTexto);
                });
    }
}