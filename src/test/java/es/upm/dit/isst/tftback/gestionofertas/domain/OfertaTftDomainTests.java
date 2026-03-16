package es.upm.dit.isst.tftback.gestionofertas.domain;

import es.upm.dit.isst.tftback.common.domain.*;
import org.junit.jupiter.api.*;

import static org.assertj.core.api.Assertions.*;

class OfertaTftDomainTests {

    @Test
    void publicaYEditaOfertaDeProfesor() {
        OfertaProfesor oferta = new OfertaProfesor("plan-1", "prof-1", "Titulo", "Tema", "Objetivos");

        oferta.editar("Nuevo titulo", "Nuevo tema", "Nuevos objetivos");

        assertThat(oferta.getEstado()).isEqualTo(EstadoOferta.PUBLICADA);
        assertThat(oferta.getTitulo()).isEqualTo("Nuevo titulo");
        assertThat(oferta.getTema()).isEqualTo("Nuevo tema");
    }

    @Test
    void publicaYEditaOfertaDeAlumno() {
        OfertaAlumno oferta = new OfertaAlumno("plan-1", "alu-1", "Titulo", "Resumen", "Tardes", "CV");

        oferta.editar("Titulo nuevo", "Resumen nuevo", "Mananas", "CV nuevo");

        assertThat(oferta.getResumen()).isEqualTo("Resumen nuevo");
        assertThat(oferta.getDisponibilidad()).isEqualTo("Mananas");
    }

    @Test
    void noPermiteEditarOfertaRetirada() {
        OfertaProfesor oferta = new OfertaProfesor("plan-1", "prof-1", "Titulo", "Tema", "Objetivos");
        oferta.retirar();

        assertThatThrownBy(() -> oferta.editar("Nuevo", null, null))
                .isInstanceOf(InvalidStateTransition.class);
    }

    @Test
    void retiradaEsIdempotente() {
        OfertaAlumno oferta = new OfertaAlumno("plan-1", "alu-1", "Titulo", null, null, null);

        oferta.retirar();
        oferta.retirar();

        assertThat(oferta.getEstado()).isEqualTo(EstadoOferta.RETIRADA);
    }
}
