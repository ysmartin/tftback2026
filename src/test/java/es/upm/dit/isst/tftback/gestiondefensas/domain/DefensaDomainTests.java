package es.upm.dit.isst.tftback.gestiondefensas.domain;

import java.time.*;

import es.upm.dit.isst.tftback.common.domain.*;
import org.junit.jupiter.api.*;

import static org.assertj.core.api.Assertions.*;

class DefensaDomainTests {

    @Test
    void cicloDeSesionYDefensaHastaActaDefinitiva() {
        SesionDefensa sesion = crearSesionValida();

        Defensa defensa = sesion.programarDefensa(new TftRef("alu-1", "plan-1"), LocalTime.of(10, 0));
        defensa.reprogramar(LocalTime.of(11, 15));
        defensa.registrarActaProvisional(9.3f, "Excelente trabajo.");
        defensa.firmarActa("prof-1", sesion.getTribunal());
        defensa.firmarActa("prof-2", sesion.getTribunal());
        defensa.elevarADefinitiva(total -> 1, 10, 0);

        assertThat(defensa.getEstado()).isEqualTo(EstadoDefensa.DEFINITIVA);
        assertThat(defensa.getActa()).isNotNull();
        assertThat(defensa.getActa().getFirmantes()).containsExactlyInAnyOrder("prof-1", "prof-2");
    }

    @Test
    void noPermiteTribunalConProfesoresRepetidos() {
        assertThatThrownBy(() -> new Tribunal("prof-1", "prof-1", "prof-3", "prof-4"))
                .isInstanceOf(DomainRuleViolation.class);
    }

    @Test
    void noPermiteProgramarDosVecesElMismoTftEnLaSesion() {
        SesionDefensa sesion = crearSesionValida();
        sesion.programarDefensa(new TftRef("alu-1", "plan-1"), LocalTime.of(10, 0));

        assertThatThrownBy(() -> sesion.programarDefensa(new TftRef("alu-1", "plan-1"), LocalTime.of(11, 0)))
                .isInstanceOf(InvalidStateTransition.class);
    }

    @Test
    void noPermiteReprogramarCuandoYaHayActa() {
        SesionDefensa sesion = crearSesionValida();
        Defensa defensa = sesion.programarDefensa(new TftRef("alu-1", "plan-1"), LocalTime.of(10, 0));
        defensa.registrarActaProvisional(7.5f, null);

        assertThatThrownBy(() -> defensa.reprogramar(LocalTime.of(12, 0)))
                .isInstanceOf(InvalidStateTransition.class);
    }

    @Test
    void noPermiteMhConNotaInferiorA9() {
        SesionDefensa sesion = crearSesionValida();
        Defensa defensa = sesion.programarDefensa(new TftRef("alu-1", "plan-1"), LocalTime.of(10, 0));

        assertThatThrownBy(() -> defensa.registrarActaProvisional(8.9f, "No deberia permitirse"))
                .isInstanceOf(DomainRuleViolation.class);
    }

    @Test
    void noPermiteFirmarFueraDelTribunal() {
        SesionDefensa sesion = crearSesionValida();
        Defensa defensa = sesion.programarDefensa(new TftRef("alu-1", "plan-1"), LocalTime.of(10, 0));
        defensa.registrarActaProvisional(7.5f, null);

        assertThatThrownBy(() -> defensa.firmarActa("prof-9", sesion.getTribunal()))
                .isInstanceOf(DomainRuleViolation.class);
    }

    @Test
    void noPermiteElevarSinFirmasSuficientes() {
        SesionDefensa sesion = crearSesionValida();
        Defensa defensa = sesion.programarDefensa(new TftRef("alu-1", "plan-1"), LocalTime.of(10, 0));
        defensa.registrarActaProvisional(7.5f, null);
        defensa.firmarActa("prof-1", sesion.getTribunal());

        assertThatThrownBy(() -> defensa.elevarADefinitiva(total -> 1, 10, 0))
                .isInstanceOf(InvalidStateTransition.class);
    }

    private SesionDefensa crearSesionValida() {
        Convocatoria convocatoria = new Convocatoria("plan-1", new CursoAcademico("2025/2026"), "Junio");
        Tribunal tribunal = new Tribunal("prof-1", "prof-2", "prof-3", "prof-4");
        CalendarioAcademico calendario = new CalendarioAcademico() {
            @Override
            public boolean programacionAbierta(Convocatoria convocatoria) {
                return true;
            }

            @Override
            public boolean esFechaSesionValida(Convocatoria convocatoria, LocalDate fechaCelebracion) {
                return true;
            }
        };
        return SesionDefensa.programar(convocatoria, LocalDate.of(2026, 6, 18), tribunal, calendario);
    }
}
