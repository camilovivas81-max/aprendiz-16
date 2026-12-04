package co.sena.adso.simulador;

import co.sena.adso.simulador.client.ProveedorClient;
import co.sena.adso.simulador.dto.UtilidadRequest;
import co.sena.adso.simulador.dto.UtilidadResponse;
import co.sena.adso.simulador.service.SimuladorUtilidadesService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.client.ClientHttpRequestFactory;
import org.springframework.test.web.client.ExpectedCount;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class SimuladorUtilidadesTest {

    private static final String RUTA_PROVEEDOR = "/api/proporciones/calcular";
    private static final String URL_PROVEEDOR = "http://localhost:8090" + RUTA_PROVEEDOR;

    private MockRestServiceServer mockServer;
    private SimuladorUtilidadesService service;

    @BeforeEach
    void setUp() {
        RestClient.Builder builder = RestClient.builder();
        mockServer = MockRestServiceServer.bindTo(builder).build();
        ProveedorClient client = new ProveedorClient(builder, "http://localhost:8090", (ClientHttpRequestFactory) null);
        service = new SimuladorUtilidadesService(client);
    }

    private UtilidadRequest solicitudValida() {
        UtilidadRequest request = new UtilidadRequest();
        request.setRutaProveedor(RUTA_PROVEEDOR);
        request.setValores(List.of(new BigDecimal("10"), new BigDecimal("20"), new BigDecimal("30")));
        request.setObjetivo(new BigDecimal("60"));
        return request;
    }

    @Test
    void simular_casoExitoso_retornaRespuestaCompleta() {
        mockServer.expect(ExpectedCount.once(), requestTo(URL_PROVEEDOR))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withSuccess("""
                        {
                          "estado": "OK",
                          "resultado": 60.00,
                          "proporciones": [16.67, 33.33, 50.00]
                        }
                        """, MediaType.APPLICATION_JSON));

        UtilidadResponse response = service.ejecutarSimulacion(solicitudValida());

        assertNotNull(response);
        assertEquals("OK", response.getEstado());
        assertEquals(0, new BigDecimal("60.00").compareTo(response.getResultado()));
        mockServer.verify();
    }

    @Test
    void simular_datosInvalidos_lanzaSolicitudInvalidaSinLlamarProveedor() {
        mockServer.expect(ExpectedCount.never(), requestTo(URL_PROVEEDOR));

        UtilidadRequest request = new UtilidadRequest();
        request.setRutaProveedor(RUTA_PROVEEDOR);
        request.setValores(List.of());

        assertThrows(SimuladorUtilidadesService.SolicitudInvalidaException.class,
                () -> service.ejecutarSimulacion(request));
        mockServer.verify();
    }

    @Test
    void simular_proveedorResponde400_lanzaRechazoDatosRechazados() {
        mockServer.expect(ExpectedCount.once(), requestTo(URL_PROVEEDOR))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withStatus(HttpStatus.BAD_REQUEST)
                        .contentType(MediaType.APPLICATION_JSON)
                        .body("{\"codigo\":\"DATOS_INVALIDOS\",\"mensaje\":\"Datos rechazados por proveedor\"}"));

        assertThrows(Exception.class, () -> service.ejecutarSimulacion(solicitudValida()));
        mockServer.verify();
    }

    @Test
    void simular_proveedorResponde500_lanzaProveedorNoDisponible() {
        mockServer.expect(ExpectedCount.once(), requestTo(URL_PROVEEDOR))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withStatus(HttpStatus.INTERNAL_SERVER_ERROR));

        assertThrows(Exception.class, () -> service.ejecutarSimulacion(solicitudValida()));
        mockServer.verify();
    }
}
