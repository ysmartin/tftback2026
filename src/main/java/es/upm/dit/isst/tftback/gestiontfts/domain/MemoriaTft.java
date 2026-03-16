package es.upm.dit.isst.tftback.gestiontfts.domain;

import com.fasterxml.jackson.annotation.*;
import es.upm.dit.isst.tftback.common.domain.*;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

@Embeddable
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class MemoriaTft {

    @Getter(AccessLevel.NONE)
    @NotNull
    @Enumerated(EnumType.STRING)
    private EstadoMemoria estadoMemoria;

    @NotBlank
    private String uriDocumento;

    @JsonIgnore
    private String motivoInvalidacion;

    public MemoriaTft(String uriDocumento) {
        if (uriDocumento == null || uriDocumento.isBlank()) {
            throw new DomainRuleViolation("La URI del documento es obligatoria.");
        }
        this.uriDocumento = uriDocumento;
        estadoMemoria = EstadoMemoria.VIGENTE;
    }

    public void invalidar(String motivo) {
        if (estadoMemoria == EstadoMemoria.INVALIDADA) {
            throw new DomainRuleViolation("La memoria ya estaba invalidada.");
        }
        if (motivo == null || motivo.isBlank()) {
            throw new DomainRuleViolation("El motivo de invalidacion es obligatorio.");
        }
        estadoMemoria = EstadoMemoria.INVALIDADA;
        motivoInvalidacion = motivo;
    }

    public boolean estaVigente() {
        return estadoMemoria == EstadoMemoria.VIGENTE;
    }

    public EstadoMemoria getEstado() {
        return estadoMemoria;
    }
}
