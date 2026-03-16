package es.upm.dit.isst.tftback.gestionofertas.domain;

import es.upm.dit.isst.tftback.common.domain.*;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Inheritance(strategy = InheritanceType.TABLE_PER_CLASS)
public abstract class OfertaTft {

    @Id
    @GeneratedValue
    private Long ofertaId;

    @NotBlank
    private String planId;

    @NotBlank
    private String publicadoPorId;

    @NotBlank
    @Setter(AccessLevel.PROTECTED)
    private String titulo;

    @NotNull
    @Enumerated(EnumType.STRING)
    private EstadoOferta estado;

    protected OfertaTft(String planId, String publicadoPorId, String titulo) {
        requireTexto(planId, "El plan de estudios es obligatorio.");
        requireTexto(publicadoPorId, "El identificador del publicador es obligatorio.");
        requireTexto(titulo, "El titulo es obligatorio.");
        this.planId = planId;
        this.publicadoPorId = publicadoPorId;
        this.titulo = titulo;
        estado = EstadoOferta.PUBLICADA;
    }

    public void publicar() {
        estado = EstadoOferta.PUBLICADA;
    }

    public void retirar() {
        estado = EstadoOferta.RETIRADA;
    }

    public void editarTitulo(String nuevoTitulo) {
        ensureEditable();
        requireTexto(nuevoTitulo, "El titulo es obligatorio.");
        titulo = nuevoTitulo;
    }

    protected void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    protected void ensureEditable() {
        if (estado == EstadoOferta.RETIRADA) {
            throw new InvalidStateTransition("Una oferta retirada no puede editarse.");
        }
    }

    protected void requireTexto(String valor, String mensaje) {
        if (valor == null || valor.isBlank()) {
            throw new DomainRuleViolation(mensaje);
        }
    }

    public abstract String getTipo();
}
