package es.upm.dit.isst.tftback.gestiontfts.application;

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
class GestionTftsApiIntegrationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void creaRecuperaYCompletaFlujoNominalDeTft() throws Exception {
        mockMvc.perform(put("/api-web-tft/alumnos/al-1/planes-estudio/plan-1/tft")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "tutorId": "prof-1",
                                  "idiomaMemoria": "es"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.estado").value("SOLICITADO"))
                .andExpect(jsonPath("$.idiomaMemoria").value("es"));

        mockMvc.perform(put("/api-web-tft/alumnos/al-1/planes-estudio/plan-1/tft/decisiones/tutor")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "decision": "ACEPTAR"
                                }
                                """))
                .andExpect(status().isNoContent());

        mockMvc.perform(put("/api-web-tft/alumnos/al-1/planes-estudio/plan-1/tft/decisiones/coa-inscripcion")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "decision": "APROBADA"
                                }
                                """))
                .andExpect(status().isNoContent());

        mockMvc.perform(put("/api-web-tft/alumnos/al-1/planes-estudio/plan-1/tft/memoria")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "uriDocumento": "https://repo.example/memoria.pdf",
                                  "idioma": "en"
                                }
                                """))
                .andExpect(status().isNoContent());

        mockMvc.perform(put("/api-web-tft/alumnos/al-1/planes-estudio/plan-1/tft/solicitudes/defensa"))
                .andExpect(status().isNoContent());

        mockMvc.perform(put("/api-web-tft/alumnos/al-1/planes-estudio/plan-1/tft/decisiones/coa-defensa")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "decision": "APROBADA"
                                }
                                """))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api-web-tft/alumnos/al-1/planes-estudio/plan-1/tft"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("DEFENSA_SOLICITADA"))
                .andExpect(jsonPath("$.idiomaMemoria").value("en"))
                .andExpect(jsonPath("$.memoria.estado").value("VIGENTE"))
                .andExpect(jsonPath("$.resoluciones.length()").value(2));
    }

    @Test
    void repetirSolicitudIdenticaDevuelve200YSolicitudDistinta409() throws Exception {
        String body = """
                {
                  "tutorId": "prof-2",
                  "idiomaMemoria": "es"
                }
                """;

        mockMvc.perform(put("/api-web-tft/alumnos/al-2/planes-estudio/plan-2/tft")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated());

        mockMvc.perform(put("/api-web-tft/alumnos/al-2/planes-estudio/plan-2/tft")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tutorId").value("prof-2"));

        mockMvc.perform(put("/api-web-tft/alumnos/al-2/planes-estudio/plan-2/tft")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "tutorId": "prof-3",
                                  "idiomaMemoria": "es"
                                }
                                """))
                .andExpect(status().isConflict())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    void recursosInexistentesYEnumsInvalidosSeTraducenACodigosEsperados() throws Exception {
        mockMvc.perform(get("/api-web-tft/alumnos/al-404/planes-estudio/plan-404/tft"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(404));

        mockMvc.perform(put("/api-web-tft/alumnos/al-3/planes-estudio/plan-3/tft")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "tutorId": "prof-3",
                                  "idiomaMemoria": "es"
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(put("/api-web-tft/alumnos/al-3/planes-estudio/plan-3/tft/decisiones/tutor")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "decision": "INVALIDA"
                                }
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void transicionesInvalidasYReglasDeNegocioSeTraducenA409Y422() throws Exception {
        mockMvc.perform(put("/api-web-tft/alumnos/al-4/planes-estudio/plan-4/tft")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "tutorId": "prof-4",
                                  "idiomaMemoria": "es"
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(put("/api-web-tft/alumnos/al-4/planes-estudio/plan-4/tft/solicitudes/defensa"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));

        mockMvc.perform(put("/api-web-tft/alumnos/al-4/planes-estudio/plan-4/tft/decisiones/coa-defensa")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "decision": "APROBADA"
                                }
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));

        mockMvc.perform(put("/api-web-tft/alumnos/al-4/planes-estudio/plan-4/tft")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "tutorId": "prof-4",
                                  "idiomaMemoria": "fr"
                                }
                                """))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.status").value(422));
    }

                @Test
                void decisionDenegarConMotivoVacioDa400YSinMotivoDa422() throws Exception {
                                mockMvc.perform(put("/api-web-tft/alumnos/al-5/planes-estudio/plan-5/tft")
                                                                                                .contentType(MediaType.APPLICATION_JSON)
                                                                                                .content("""
                                                                                                                                {
                                                                                                                                        "tutorId": "prof-5",
                                                                                                                                        "idiomaMemoria": "es"
                                                                                                                                }
                                                                                                                                """))
                                                                .andExpect(status().isCreated());

                                mockMvc.perform(put("/api-web-tft/alumnos/al-5/planes-estudio/plan-5/tft/decisiones/tutor")
                                                                                                .contentType(MediaType.APPLICATION_JSON)
                                                                                                .content("""
                                                                                                                                {
                                                                                                                                        "decision": "DENEGAR",
                                                                                                                                        "motivo": ""
                                                                                                                                }
                                                                                                                                """))
                                                                .andExpect(status().isBadRequest())
                                                                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                                                                .andExpect(jsonPath("$.status").value(400));

                                mockMvc.perform(put("/api-web-tft/alumnos/al-5/planes-estudio/plan-5/tft/decisiones/tutor")
                                                                                                .contentType(MediaType.APPLICATION_JSON)
                                                                                                .content("""
                                                                                                                                {
                                                                                                                                        "decision": "DENEGAR"
                                                                                                                                }
                                                                                                                                """))
                                                                .andExpect(status().isUnprocessableEntity())
                                                                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                                                                .andExpect(jsonPath("$.status").value(422));
                }
}
