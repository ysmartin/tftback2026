package es.upm.dit.isst.tftback.gestiondefensas.application;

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

import es.upm.dit.isst.tftback.gestiondefensas.domain.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class GestionDefensasApiIntegrationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private ConvocatoriaRepository convocatoriaRepository;

    @Test
    void programaSesionYGestionaDefensaHastaActaDefinitiva() throws Exception {
        Convocatoria convocatoria = convocatoriaRepository.save(
                new Convocatoria("plan-1", new CursoAcademico("2025-2026"), "JUNIO"));

        MvcResult sesionResult = mockMvc.perform(post("/api-web-tft/convocatorias/{convocatoriaId}/sesiones-defensa", convocatoria.getConvocatoriaId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "fechaCelebracion": "2026-06-20",
                                  "tribunal": {
                                    "presidenteId": "prof-a",
                                    "secretarioId": "prof-b",
                                    "vocalId": "prof-c",
                                    "suplenteId": "prof-d"
                                  }
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.tribunal.presidenteId").value("prof-a"))
                .andReturn();

        Long sesionId = objectMapper.readTree(sesionResult.getResponse().getContentAsString()).get("sesionId").asLong();

        MvcResult defensaResult = mockMvc.perform(post("/api-web-tft/convocatorias/{convocatoriaId}/sesiones-defensa/{sesionId}/defensas", convocatoria.getConvocatoriaId(), sesionId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "tftRef": {
                                    "alumnoId": "al-1",
                                    "planId": "plan-1"
                                  },
                                  "horaPrevista": "10:00:00"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.estado").value("PROGRAMADA"))
                .andReturn();

        Long defensaId = objectMapper.readTree(defensaResult.getResponse().getContentAsString()).get("defensaId").asLong();

        mockMvc.perform(patch("/api-web-tft/convocatorias/{convocatoriaId}/sesiones-defensa/{sesionId}/defensas/{defensaId}",
                                convocatoria.getConvocatoriaId(), sesionId, defensaId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("\"10:30:00\""))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.horaPrevista").value("10:30:00"));

        mockMvc.perform(put("/api-web-tft/convocatorias/{convocatoriaId}/sesiones-defensa/{sesionId}/defensas/{defensaId}/acta",
                                convocatoria.getConvocatoriaId(), sesionId, defensaId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nota": 9.5,
                                  "propuestaMH": {
                                    "justificacion": "Excelente defensa"
                                  }
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nota").value(9.5))
                .andExpect(jsonPath("$.propuestaMH.justificacion").value("Excelente defensa"));

        mockMvc.perform(put("/api-web-tft/convocatorias/{convocatoriaId}/sesiones-defensa/{sesionId}/defensas/{defensaId}/acta/firmas/{profesorId}",
                                convocatoria.getConvocatoriaId(), sesionId, defensaId, "prof-a"))
                .andExpect(status().isNoContent());

        mockMvc.perform(put("/api-web-tft/convocatorias/{convocatoriaId}/sesiones-defensa/{sesionId}/defensas/{defensaId}/acta/firmas/{profesorId}",
                                convocatoria.getConvocatoriaId(), sesionId, defensaId, "prof-b"))
                .andExpect(status().isNoContent());

        mockMvc.perform(put("/api-web-tft/convocatorias/{convocatoriaId}/sesiones-defensa/{sesionId}/defensas/{defensaId}/acta/definitiva",
                                convocatoria.getConvocatoriaId(), sesionId, defensaId))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api-web-tft/convocatorias/{convocatoriaId}/sesiones-defensa/{sesionId}/defensas/{defensaId}", convocatoria.getConvocatoriaId(), sesionId, defensaId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("DEFINITIVA"));

        mockMvc.perform(get("/api-web-tft/convocatorias/{convocatoriaId}/sesiones-defensa/{sesionId}/defensas/{defensaId}/acta", convocatoria.getConvocatoriaId(), sesionId, defensaId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firmantes.length()").value(2));
    }

    @Test
    void sesionesInexistentesYMhInvalidaSeTraducenA404Y422() throws Exception {
        Convocatoria convocatoria = convocatoriaRepository.save(
                new Convocatoria("plan-2", new CursoAcademico("2025-2026"), "JULIO"));

        mockMvc.perform(get("/api-web-tft/convocatorias/{convocatoriaId}/sesiones-defensa/{sesionId}", convocatoria.getConvocatoriaId(), 999L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));

        MvcResult sesionResult = mockMvc.perform(post("/api-web-tft/convocatorias/{convocatoriaId}/sesiones-defensa", convocatoria.getConvocatoriaId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "fechaCelebracion": "2026-07-10",
                                  "tribunal": {
                                    "presidenteId": "prof-e",
                                    "secretarioId": "prof-f",
                                    "vocalId": "prof-g",
                                    "suplenteId": "prof-h"
                                  }
                                }
                                """))
                .andExpect(status().isCreated())
                .andReturn();

        Long sesionId = objectMapper.readTree(sesionResult.getResponse().getContentAsString()).get("sesionId").asLong();

        MvcResult defensaResult = mockMvc.perform(post("/api-web-tft/convocatorias/{convocatoriaId}/sesiones-defensa/{sesionId}/defensas", convocatoria.getConvocatoriaId(), sesionId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "tftRef": {
                                    "alumnoId": "al-2",
                                    "planId": "plan-2"
                                  },
                                  "horaPrevista": "09:00:00"
                                }
                                """))
                .andExpect(status().isCreated())
                .andReturn();

        Long defensaId = objectMapper.readTree(defensaResult.getResponse().getContentAsString()).get("defensaId").asLong();

        mockMvc.perform(put("/api-web-tft/convocatorias/{convocatoriaId}/sesiones-defensa/{sesionId}/defensas/{defensaId}/acta",
                                convocatoria.getConvocatoriaId(), sesionId, defensaId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nota": 8.5,
                                  "propuestaMH": {
                                    "justificacion": "No deberia permitir MH"
                                  }
                                }
                                """))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.status").value(422));
    }

    @Test
    void firmasInvalidasYTransicionesInvalidasDeActaSeTraducenA422Y409() throws Exception {
        Convocatoria convocatoria = convocatoriaRepository.save(
                new Convocatoria("plan-3", new CursoAcademico("2025-2026"), "JULIO"));

        MvcResult sesionResult = mockMvc.perform(post("/api-web-tft/convocatorias/{convocatoriaId}/sesiones-defensa", convocatoria.getConvocatoriaId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "fechaCelebracion": "2026-07-15",
                                  "tribunal": {
                                    "presidenteId": "prof-i",
                                    "secretarioId": "prof-j",
                                    "vocalId": "prof-k",
                                    "suplenteId": "prof-l"
                                  }
                                }
                                """))
                .andExpect(status().isCreated())
                .andReturn();

        Long sesionId = objectMapper.readTree(sesionResult.getResponse().getContentAsString()).get("sesionId").asLong();

        MvcResult defensaResult = mockMvc.perform(post("/api-web-tft/convocatorias/{convocatoriaId}/sesiones-defensa/{sesionId}/defensas", convocatoria.getConvocatoriaId(), sesionId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "tftRef": {
                                    "alumnoId": "al-3",
                                    "planId": "plan-3"
                                  },
                                  "horaPrevista": "11:00:00"
                                }
                                """))
                .andExpect(status().isCreated())
                .andReturn();

        Long defensaId = objectMapper.readTree(defensaResult.getResponse().getContentAsString()).get("defensaId").asLong();

        mockMvc.perform(put("/api-web-tft/convocatorias/{convocatoriaId}/sesiones-defensa/{sesionId}/defensas/{defensaId}/acta/definitiva",
                                convocatoria.getConvocatoriaId(), sesionId, defensaId))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));

        mockMvc.perform(put("/api-web-tft/convocatorias/{convocatoriaId}/sesiones-defensa/{sesionId}/defensas/{defensaId}/acta",
                                convocatoria.getConvocatoriaId(), sesionId, defensaId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nota": 7.5
                                }
                                """))
                .andExpect(status().isOk());

        mockMvc.perform(put("/api-web-tft/convocatorias/{convocatoriaId}/sesiones-defensa/{sesionId}/defensas/{defensaId}/acta/firmas/{profesorId}",
                                convocatoria.getConvocatoriaId(), sesionId, defensaId, "prof-x"))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.status").value(422));

        mockMvc.perform(patch("/api-web-tft/convocatorias/{convocatoriaId}/sesiones-defensa/{sesionId}/defensas/{defensaId}",
                                convocatoria.getConvocatoriaId(), sesionId, defensaId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("\"11:30:00\""))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    void noPermiteProgramarDosVecesElMismoTftEnUnaSesionYDevuelve409() throws Exception {
        Convocatoria convocatoria = convocatoriaRepository.save(
                new Convocatoria("plan-4", new CursoAcademico("2025-2026"), "JULIO"));

        MvcResult sesionResult = mockMvc.perform(post("/api-web-tft/convocatorias/{convocatoriaId}/sesiones-defensa", convocatoria.getConvocatoriaId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "fechaCelebracion": "2026-07-20",
                                  "tribunal": {
                                    "presidenteId": "prof-m",
                                    "secretarioId": "prof-n",
                                    "vocalId": "prof-o",
                                    "suplenteId": "prof-p"
                                  }
                                }
                                """))
                .andExpect(status().isCreated())
                .andReturn();

        Long sesionId = objectMapper.readTree(sesionResult.getResponse().getContentAsString()).get("sesionId").asLong();

        String defensaBody = """
                {
                  "tftRef": {
                    "alumnoId": "al-4",
                    "planId": "plan-4"
                  },
                  "horaPrevista": "12:00:00"
                }
                """;

        mockMvc.perform(post("/api-web-tft/convocatorias/{convocatoriaId}/sesiones-defensa/{sesionId}/defensas", convocatoria.getConvocatoriaId(), sesionId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(defensaBody))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api-web-tft/convocatorias/{convocatoriaId}/sesiones-defensa/{sesionId}/defensas", convocatoria.getConvocatoriaId(), sesionId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(defensaBody))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }
}
