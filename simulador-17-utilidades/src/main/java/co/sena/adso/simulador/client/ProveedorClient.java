package co.sena.adso.simulador.client;

import co.sena.adso.simulador.dto.UtilidadRequest;
import co.sena.adso.simulador.dto.UtilidadResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import java.time.Duration;

@Component
public class ProveedorClient {

    private final RestClient restClient;

    public ProveedorClient(
            RestClient.Builder restClientBuilder,
            @Value("${proveedor.url}") String proveedorUrl) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofSeconds(2));
        factory.setReadTimeout(Duration.ofSeconds(2));

        this.restClient = restClientBuilder
                .baseUrl(proveedorUrl)
                .requestFactory(factory)
                .build();
    }

    public UtilidadResponse consultarProveedor(String ruta, UtilidadRequest payload) {
        String rutaLimpia = (ruta == null || ruta.isBlank()) ? "/api/proporciones/calcular" : ruta;

        try {
            return restClient.post()
                    .uri(rutaLimpia)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(payload)
                    .retrieve()
                    .onStatus(HttpStatusCode::is4xxClientError, (req, res) -> {
                        String detalle = new String(res.getBody().readAllBytes());
                        throw new ProveedorRechazoException(res.getStatusCode().value(), detalle);
                    })
                    .onStatus(HttpStatusCode::is5xxServerError, (req, res) -> {
                        throw new ProveedorNoDisponibleException(
                                "El proveedor respondió con error " + res.getStatusCode().value());
                    })
                    .body(UtilidadResponse.class);
        } catch (ProveedorRechazoException | ProveedorNoDisponibleException ex) {
            throw ex;
        } catch (ResourceAccessException ex) {
            throw new ProveedorNoDisponibleException(
                    "Tiempo de espera agotado o proveedor no disponible", ex);
        } catch (RestClientResponseException ex) {
            if (ex.getStatusCode().is4xxClientError()) {
                throw new ProveedorRechazoException(
                        ex.getStatusCode().value(), ex.getResponseBodyAsString());
            }
            throw new ProveedorNoDisponibleException(
                    "Error inesperado del proveedor: " + ex.getStatusCode().value(), ex);
        }
    }
}