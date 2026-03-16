package es.upm.dit.isst.tftback;

import java.time.*;

import es.upm.dit.isst.tftback.gestiondefensas.domain.*;
import es.upm.dit.isst.tftback.gestionofertas.domain.*;
import es.upm.dit.isst.tftback.gestiontfts.domain.*;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.*;
import org.springframework.boot.test.autoconfigure.orm.jpa.*;

import static org.assertj.core.api.Assertions.*;

@DataJpaTest
class DomainJpaMappingTests {

    @Autowired
    private TftRepository tftRepository;

    @Autowired
    private OfertaRepository ofertaRepository;

    @Autowired
    private ConvocatoriaRepository convocatoriaRepository;

    @Autowired
    private SesionDefensaRepository sesionDefensaRepository;

    @Autowired
    private TestEntityManager entityManager;

    @Test
    void persisteTftConMemoriaYResoluciones() {
        Tft tft = Tft.solicitarInscripcion(
                new TftId("alu-1", "plan-1"),
                "prof-1",
                Idioma.ES,
                (expediente, matricula, planId) -> true,
                new ExpedienteSnapshot("alu-1", "plan-1", true),
                new MatriculaAnualSnapshot("alu-1", "plan-1", "2025/2026", true));
        tft.tutorAceptar();
        tft.registrarResolucionCoaInscripcion(DecisionCoa.APROBADA, "", LocalDate.of(2026, 3, 1));
        tft.depositarMemoria("urn:memoria:1", Idioma.ES);

        tftRepository.saveAndFlush(tft);
        entityManager.clear();

        Tft recuperado = tftRepository.findById(new TftId("alu-1", "plan-1")).orElseThrow();

        assertThat(recuperado.getMemoria()).isNotNull();
        assertThat(recuperado.getResoluciones()).hasSize(1);
        assertThat(recuperado.getIdiomaMemoria()).isEqualTo(Idioma.ES);
    }

    @Test
    void persisteOfertaTablePerClass() {
        OfertaAlumno oferta = new OfertaAlumno("plan-1", "alu-1", "Titulo", "Resumen", "Tardes", "CV");

        Long ofertaId = ofertaRepository.saveAndFlush(oferta).getOfertaId();
        entityManager.clear();

        OfertaAlumno recuperada = (OfertaAlumno) ofertaRepository.findById(ofertaId).orElseThrow();

        assertThat(recuperada.getResumen()).isEqualTo("Resumen");
        assertThat(recuperada.getDisponibilidad()).isEqualTo("Tardes");
    }

    @Test
    void persisteSesionConTribunalYDefensas() {
        Convocatoria convocatoria = convocatoriaRepository.saveAndFlush(
                new Convocatoria("plan-1", new CursoAcademico("2025/2026"), "Junio"));
        SesionDefensa sesion = SesionDefensa.programar(
                convocatoria,
                LocalDate.of(2026, 6, 18),
                new Tribunal("prof-1", "prof-2", "prof-3", "prof-4"),
                null);
        sesion.programarDefensa(new TftRef("alu-1", "plan-1"), LocalTime.of(10, 0))
                .registrarActaProvisional(8.5f, null);

        Long sesionId = sesionDefensaRepository.saveAndFlush(sesion).getSesionId();
        entityManager.clear();

        SesionDefensa recuperada = sesionDefensaRepository.findById(sesionId).orElseThrow();

        assertThat(recuperada.getTribunal().getPresidenteId()).isEqualTo("prof-1");
        assertThat(recuperada.getDefensas()).hasSize(1);
        assertThat(recuperada.getDefensas().get(0).getActa()).isNotNull();
    }
}
