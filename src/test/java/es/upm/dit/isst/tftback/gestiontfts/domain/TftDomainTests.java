package es.upm.dit.isst.tftback.gestiontfts.domain;

import java.time.*;

import es.upm.dit.isst.tftback.common.domain.*;
import org.junit.jupiter.api.*;

import static org.assertj.core.api.Assertions.*;

class TftDomainTests {

    @Test
    void cicloDeVidaCompletoConDenegacionDeDefensa() {
        Tft tft = crearTft();

        tft.tutorAceptar();
        tft.registrarResolucionCoaInscripcion(DecisionCoa.APROBADA, "", LocalDate.of(2026, 3, 1));
        tft.depositarMemoria("urn:memoria:1", Idioma.ES);
        tft.solicitarDefensa();
        tft.registrarResolucionCoaDefensa(
                DecisionCoa.DENEGADA,
                "Falta documentacion.",
                LocalDate.of(2026, 6, 1),
                (expediente, matricula, planId) -> true,
                new ExpedienteSnapshot("alu-1", "plan-1", true),
                new MatriculaAnualSnapshot("alu-1", "plan-1", "2025/2026", true));

        assertThat(tft.getEstado()).isEqualTo(EstadoTft.COA_APROBADO);
        assertThat(tft.getMemoria()).isNotNull();
        assertThat(tft.getMemoria().getEstado()).isEqualTo(EstadoMemoria.INVALIDADA);
        assertThat(tft.getResoluciones()).hasSize(2);
        assertThat(tft.getResoluciones().get(1).getTramite()).isEqualTo(TipoTramiteCoa.DEFENSA);
    }

    @Test
    void noPermiteAceptarDosVeces() {
        Tft tft = crearTft();

        tft.tutorAceptar();

        assertThatThrownBy(tft::tutorAceptar)
                .isInstanceOf(InvalidStateTransition.class)
                .hasMessageContaining("aceptarse");
    }

    @Test
    void noPermiteDepositarMemoriaSinAprobacionCoa() {
        Tft tft = crearTft();

        assertThatThrownBy(() -> tft.depositarMemoria("urn:memoria:1", Idioma.ES))
                .isInstanceOf(InvalidStateTransition.class);
    }

    @Test
    void noPermiteSolicitarDefensaSinMemoriaVigente() {
        Tft tft = crearTft();
        tft.tutorAceptar();
        tft.registrarResolucionCoaInscripcion(DecisionCoa.APROBADA, "", LocalDate.of(2026, 3, 1));

        assertThatThrownBy(tft::solicitarDefensa)
                .isInstanceOf(InvalidStateTransition.class);
    }

    @Test
    void noPermiteInvalidarMemoriaInexistente() {
        Tft tft = crearTft();

        assertThatThrownBy(() -> tft.invalidarMemoria("Motivo"))
                .isInstanceOf(InvalidStateTransition.class);
    }

    @Test
    void validaRequisitosEnLaSolicitud() {
        assertThatThrownBy(() -> Tft.solicitarInscripcion(
                new TftId("alu-1", "plan-1"),
                "prof-1",
                Idioma.ES,
                (expediente, matricula, planId) -> false,
                new ExpedienteSnapshot("alu-1", "plan-1", false),
                new MatriculaAnualSnapshot("alu-1", "plan-1", "2025/2026", false)))
                .isInstanceOf(DomainRuleViolation.class)
                .hasMessageContaining("requisitos");
    }

    private Tft crearTft() {
        return Tft.solicitarInscripcion(
                new TftId("alu-1", "plan-1"),
                "prof-1",
                Idioma.ES,
                (expediente, matricula, planId) -> true,
                new ExpedienteSnapshot("alu-1", "plan-1", true),
                new MatriculaAnualSnapshot("alu-1", "plan-1", "2025/2026", true));
    }
}
