package es.upm.dit.isst.tftback.gestionofertas.application;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.*;
import org.springframework.boot.test.autoconfigure.web.servlet.*;
import org.springframework.boot.test.context.*;
import org.springframework.http.*;
import org.springframework.test.web.servlet.*;
import org.springframework.transaction.annotation.*;

import com.fasterxml.jackson.databind.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class GestionOfertasApiIntegrationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void publicaListaEditaYRetiraOfertas() throws Exception {
        MvcResult profesorResult = mockMvc.perform(post("/api-web-tft/ofertas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "tipo": "PROFESOR",
                                  "planId": "plan-1",
                                  "publicadoPorId": "prof-1",
                                  "titulo": "Oferta profesor",
                                  "tema": "IA",
                                  "objetivos": "Aprender Spring"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.tipo").value("PROFESOR"))
                .andReturn();

        long ofertaProfesorId = objectMapper.readTree(profesorResult.getResponse().getContentAsString()).get("ofertaId").asLong();

        mockMvc.perform(post("/api-web-tft/ofertas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "tipo": "ALUMNO",
                                  "planId": "plan-1",
                                  "publicadoPorId": "al-1",
                                  "titulo": "Oferta alumno",
                                  "resumen": "Quiero hacer un TFG web",
                                  "disponibilidad": "Tardes",
                                  "breveCV": "Java basico"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.tipo").value("ALUMNO"));

        mockMvc.perform(get("/api-web-tft/ofertas").queryParam("planId", "plan-1").queryParam("tipo", "PROFESOR"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].ofertaId").value(ofertaProfesorId));

        mockMvc.perform(patch("/api-web-tft/ofertas/{ofertaId}", ofertaProfesorId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "titulo": "Oferta profesor editada",
                                  "tema": "Arquitectura web"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.titulo").value("Oferta profesor editada"))
                .andExpect(jsonPath("$.tema").value("Arquitectura web"));

        mockMvc.perform(delete("/api-web-tft/ofertas/{ofertaId}", ofertaProfesorId))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api-web-tft/ofertas/{ofertaId}", ofertaProfesorId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("RETIRADA"));
    }

    @Test
    void editarOfertaConCamposIncompatiblesDevuelve422() throws Exception {
        MvcResult profesorResult = mockMvc.perform(post("/api-web-tft/ofertas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "tipo": "PROFESOR",
                                  "planId": "plan-2",
                                  "publicadoPorId": "prof-2",
                                  "titulo": "Oferta incompatible",
                                  "tema": "Backend"
                                }
                                """))
                .andExpect(status().isCreated())
                .andReturn();

        long ofertaProfesorId = objectMapper.readTree(profesorResult.getResponse().getContentAsString()).get("ofertaId").asLong();

        mockMvc.perform(patch("/api-web-tft/ofertas/{ofertaId}", ofertaProfesorId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "resumen": "Campo solo de alumno"
                                }
                                """))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(422));
    }

    @Test
    void publicarConCamposIncompatiblesYEditarRetiradaDevuelvenErroresEsperados() throws Exception {
        mockMvc.perform(post("/api-web-tft/ofertas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "tipo": "PROFESOR",
                                  "planId": "plan-3",
                                  "publicadoPorId": "prof-3",
                                  "titulo": "Oferta erronea",
                                  "resumen": "Campo de alumno"
                                }
                                """))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.status").value(422));

        mockMvc.perform(post("/api-web-tft/ofertas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "tipo": "ALUMNO",
                                  "planId": "plan-3",
                                  "publicadoPorId": "al-3",
                                  "titulo": "Oferta erronea",
                                  "tema": "Campo de profesor"
                                }
                                """))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.status").value(422));

        MvcResult ofertaResult = mockMvc.perform(post("/api-web-tft/ofertas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "tipo": "PROFESOR",
                                  "planId": "plan-3",
                                  "publicadoPorId": "prof-3",
                                  "titulo": "Oferta retirada",
                                  "tema": "Sistemas"
                                }
                                """))
                .andExpect(status().isCreated())
                .andReturn();

        long ofertaId = objectMapper.readTree(ofertaResult.getResponse().getContentAsString()).get("ofertaId").asLong();

        mockMvc.perform(delete("/api-web-tft/ofertas/{ofertaId}", ofertaId))
                .andExpect(status().isNoContent());

        mockMvc.perform(patch("/api-web-tft/ofertas/{ofertaId}", ofertaId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "titulo": "No deberia editar"
                                }
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));

        mockMvc.perform(get("/api-web-tft/ofertas").queryParam("tipo", "INVALIDO"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }
}
