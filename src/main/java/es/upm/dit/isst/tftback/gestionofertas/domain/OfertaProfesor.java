package es.upm.dit.isst.tftback.gestionofertas.domain;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class OfertaProfesor extends OfertaTft {

    private String tema;
    private String objetivos;

    public OfertaProfesor(String planId, String publicadoPorId, String titulo, String tema, String objetivos) {
        super(planId, publicadoPorId, titulo);
        this.tema = tema;
        this.objetivos = objetivos;
    }

    public void editar(String titulo, String tema, String objetivos) {
        ensureEditable();
        if (titulo != null && !titulo.isBlank()) {
            setTitulo(titulo);
        }
        if (tema != null) {
            this.tema = tema;
        }
        if (objetivos != null) {
            this.objetivos = objetivos;
        }
    }

    @Override
    public String getTipo() {
        return "PROFESOR";
    }
}
