package co.sena.adso.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class PonderadoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private void assertDecimalEquals(String esperadoStr, String obtenidoStr) {
        BigDecimal esperado = new BigDecimal(esperadoStr);
        BigDecimal obtenido = new BigDecimal(obtenidoStr);
        assertEquals(0, esperado.compareTo(obtenido),
                "Esperado (valor): " + esperado + " pero obtenido: " + obtenido);
    }

    // --- Casos exitosos y límites en /api/ponderado/promedio ---

    @Test
    void promedioExitosoRedondeoJustoEnLaMitadHalfUp() throws Exception {
        // 3.755 * 100 = 375.5 -> / 100 = 3.755 -> HALF_UP a 2 decimales = 3.76
        String body = """
                {
                  "notas": [
                    { "valor": 3.755, "peso": 100 }
                  ]
                }
                """;

        String json = mockMvc.perform(post("/api/ponderado/promedio")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        JsonNode root = objectMapper.readTree(json);
        assertDecimalEquals("3.76", root.get("promedio").asText());
    }

    @Test
    void promedioLimiteUnSoloElementoYNotaMaximaCinco() throws Exception {
        String body = """
                {
                  "notas": [
                    { "valor": 5, "peso": 100 }
                  ]
                }
                """;

        String json = mockMvc.perform(post("/api/ponderado/promedio")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        JsonNode root = objectMapper.readTree(json);
        assertDecimalEquals("5.00", root.get("promedio").asText());
    }

    @Test
    void promedioLimiteNotaCeroYPesosFraccionados() throws Exception {
        String body = """
                {
                  "notas": [
                    { "valor": 0, "peso": 25.5 },
                    { "valor": 4.0, "peso": 74.5 }
                  ]
                }
                """;

        String json = mockMvc.perform(post("/api/ponderado/promedio")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        JsonNode root = objectMapper.readTree(json);
        // (0 * 25.5 + 4.0 * 74.5) / 100 = 298.0 / 100 = 2.98
        assertDecimalEquals("2.98", root.get("promedio").asText());
    }

    // --- Casos exitosos y límites en /api/ponderado/nota-necesaria ---

    @Test
    void notaNecesariaExitosaConRedondeoCeiling() throws Exception {
        // meta = 4.0, nota actual = 3.0 con peso 60 -> falta peso 40
        // promedioActual = 1.80 -> diferencia = 2.20 -> (2.20 * 100) / 40 = 5.50?
        // Para que sea posible (<= 5): meta = 3.5, valor = 3.0 (peso 50) -> falta 50:
        // promedioActual = 1.50 -> dif = 2.00 -> (2.00 * 100) / 50 = 4.00
        String body = """
                {
                  "meta": 3.5,
                  "notas": [
                    { "valor": 3.0, "peso": 50 }
                  ]
                }
                """;

        String json = mockMvc.perform(post("/api/ponderado/nota-necesaria")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        JsonNode root = objectMapper.readTree(json);
        assertTrue(root.get("posible").asBoolean());
        assertDecimalEquals("4.00", root.get("notaNecesaria").asText());
    }

    @Test
    void notaNecesariaLimiteMetaSuperadaRetornaCero() throws Exception {
        String body = """
                {
                  "meta": 2.0,
                  "notas": [
                    { "valor": 5.0, "peso": 60 }
                  ]
                }
                """;

        String json = mockMvc.perform(post("/api/ponderado/nota-necesaria")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        JsonNode root = objectMapper.readTree(json);
        assertTrue(root.get("posible").asBoolean());
        assertDecimalEquals("0.00", root.get("notaNecesaria").asText());
    }

    @Test
    void notaNecesariaLimiteNoAlcanzableRetornaPosibleFalse() throws Exception {
        String body = """
                {
                  "meta": 4.5,
                  "notas": [
                    { "valor": 2.0, "peso": 50 }
                  ]
                }
                """;

        String json = mockMvc.perform(post("/api/ponderado/nota-necesaria")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        JsonNode root = objectMapper.readTree(json);
        assertFalse(root.get("posible").asBoolean());
    }

    // --- Códigos de error 400 del contrato ---

    @Test
    void errorNotaNegativaRetornaNotaInvalida() throws Exception {
        String body = """
                {
                  "notas": [
                    { "valor": -0.1, "peso": 100 }
                  ]
                }
                """;

        mockMvc.perform(post("/api/ponderado/promedio")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("NOTA_INVALIDA"));
    }

    @Test
    void errorNotaMayorCincoRetornaNotaInvalida() throws Exception {
        String body = """
                {
                  "notas": [
                    { "valor": 5.1, "peso": 100 }
                  ]
                }
                """;

        mockMvc.perform(post("/api/ponderado/promedio")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("NOTA_INVALIDA"));
    }

    @Test
    void errorSumaPesosDistintaCienRetornaPesosInvalidos() throws Exception {
        String body = """
                {
                  "notas": [
                    { "valor": 4.0, "peso": 40 },
                    { "valor": 3.0, "peso": 40 }
                  ]
                }
                """;

        mockMvc.perform(post("/api/ponderado/promedio")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("PESOS_INVALIDOS"));
    }

    @Test
    void errorPesoCeroRetornaPesosInvalidos() throws Exception {
        String body = """
                {
                  "notas": [
                    { "valor": 4.0, "peso": 0 },
                    { "valor": 3.0, "peso": 100 }
                  ]
                }
                """;

        mockMvc.perform(post("/api/ponderado/promedio")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("PESOS_INVALIDOS"));
    }

    @Test
    void errorListaVaciaRetornaSolicitudInvalida() throws Exception {
        String body = """
                {
                  "notas": []
                }
                """;

        mockMvc.perform(post("/api/ponderado/promedio")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("SOLICITUD_INVALIDA"));
    }

    @Test
    void errorJsonMalFormadoRetornaSolicitudInvalida() throws Exception {
        mockMvc.perform(post("/api/ponderado/promedio")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{ json roto"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("SOLICITUD_INVALIDA"));
    }
}