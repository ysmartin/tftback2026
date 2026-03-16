package es.upm.dit.isst.tftback.gestiondefensas.domain;

import java.time.LocalDate;

public interface CalendarioAcademico {

    boolean programacionAbierta(Convocatoria convocatoria);

    boolean esFechaSesionValida(Convocatoria convocatoria, LocalDate fechaCelebracion);
}
