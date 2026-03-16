package es.upm.dit.isst.tftback.gestionofertas.domain;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class OfertaAlumno extends OfertaTft {

    private String resumen;
    private String disponibilidad;
    private String breveCV;

    public OfertaAlumno(String planId, String publicadoPorId, String titulo, String resumen, String disponibilidad, String breveCV) {
        super(planId, publicadoPorId, titulo);
        this.resumen = resumen;
        this.disponibilidad = disponibilidad;
        this.breveCV = breveCV;
    }

    public void editar(String titulo, String resumen, String disponibilidad, String breveCV) {
        ensureEditable();
        if (titulo != null && !titulo.isBlank()) {
            setTitulo(titulo);
        }
        if (resumen != null) {
            this.resumen = resumen;
        }
        if (disponibilidad != null) {
            this.disponibilidad = disponibilidad;
        }
        if (breveCV != null) {
            this.breveCV = breveCV;
        }
    }

    @Override
    public String getTipo() {
        return "ALUMNO";
    }
}
