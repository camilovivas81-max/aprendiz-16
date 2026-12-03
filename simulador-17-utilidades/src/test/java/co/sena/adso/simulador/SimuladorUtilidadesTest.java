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
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class SimuladorUtilidadesTest {

    private MockRestServiceServer mockServer;
    private SimuladorUtilidadesService service;

    @BeforeEach
    void setUp() {
        RestClient.Builder builder = RestClient.builder();
        mockServer = MockRestServiceServer.bindTo(builder).build();
        ProveedorClient client = new ProveedorClient(builder, "http://localhost:8090");
        service = new SimuladorUtilidadesService(client);
    }

    @Test
    void simular_casoExitoso_retornaRespuestaCompleta() {
        mockServer.expect(requestTo("http://localhost:8090/api/proporciones/calcular"))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withSuccess("""
                        {
                          "estado": "OK",
                          "resultado": 60.00,
                          "proporciones": [16.67, 33.33, 50.00]
                        }
                        """, MediaType.APPLICATION_JSON));

        UtilidadRequest request = new UtilidadRequest();
        request.setRutaProveedor("/api/proporciones/calcular");
        request.setValores(List.of(new BigDecimal("10"), new BigDecimal("20"), new BigDecimal("30")));
        request.setObjetivo(new BigDecimal("60"));

        UtilidadResponse response = service.ejecutarSimulacion(request);
        assertEquals("OK", response.getEstado());
        assertEquals(0, new BigDecimal("60.00").compareTo(response.getResultado()));
        mockServer.verify();
    }

    @Test
    void simular_datosInvalidos_lanzaExcepcionSinLlamarProveedor() {
        UtilidadRequest request = new UtilidadRequest();
        request.setValores(List.of());

        assertThrows(SimuladorUtilidadesService.SolicitudInvalidaException.class,
                () -> service.ejecutarSimulacion(request));
        mockServer.verify();
    }

    @Test
    void simular_proveedorResponde400_propagaErrorCliente() {
        mockServer.expect(requestTo("http://localhost:8090/api/proporciones/calcular"))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withStatus(HttpStatus.BAD_REQUEST)
                        .contentType(MediaType.APPLICATION_JSON)
                        .body("{\"codigo\":\"DATOS_INVALIDOS\",\"mensaje\":\"Datos rechazados por proveedor\"}"));

        UtilidadRequest request = new UtilidadRequest();
        request.setValores(List.of(new BigDecimal("10")));

        assertThrows(Exception.class, () -> service.ejecutarSimulacion(request));
        mockServer.verify();
    }

    @Test
    void simular_proveedorResponde500_lanzaErrorProveedor() {
        mockServer.expect(requestTo("http://localhost:8090/api/proporciones/calcular"))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withStatus(HttpStatus.INTERNAL_SERVER_ERROR));

        UtilidadRequest request = new UtilidadRequest();
        request.setValores(List.of(new BigDecimal("10")));

        assertThrows(Exception.class, () -> service.ejecutarSimulacion(request));
        mockServer.verify();
    }
}
