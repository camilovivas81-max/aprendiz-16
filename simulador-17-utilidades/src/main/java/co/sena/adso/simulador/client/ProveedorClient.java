package co.sena.adso.simulador.client;

import co.sena.adso.simulador.dto.UtilidadRequest;
import co.sena.adso.simulador.dto.UtilidadResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.client.ClientHttpRequestFactory;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.time.Duration;

@Component
public class ProveedorClient {

    private final RestClient restClient;

    @Autowired
    public ProveedorClient(
            RestClient.Builder restClientBuilder,
            @Value("${proveedor.url}") String proveedorUrl) {
        this(restClientBuilder, proveedorUrl, defaultTimeoutFactory());
    }

    public ProveedorClient(
            RestClient.Builder restClientBuilder,
            String proveedorUrl,
            ClientHttpRequestFactory requestFactory) {
        RestClient.Builder configuredBuilder = restClientBuilder.baseUrl(proveedorUrl);
        if (requestFactory != null) {
            configuredBuilder = configuredBuilder.requestFactory(requestFactory);
        }
        this.restClient = configuredBuilder.build();
    }

    private static SimpleClientHttpRequestFactory defaultTimeoutFactory() {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofSeconds(2));
        factory.setReadTimeout(Duration.ofSeconds(2));
        return factory;
    }

    public UtilidadResponse consultarProveedor(String ruta, UtilidadRequest payload) {
        String rutaLimpia = (ruta == null || ruta.isBlank()) ? "/api/proporciones/calcular" : ruta;

        return restClient.post()
                .uri(rutaLimpia)
                .contentType(MediaType.APPLICATION_JSON)
                .body(payload)
                .retrieve()
                .body(UtilidadResponse.class);
    }
}