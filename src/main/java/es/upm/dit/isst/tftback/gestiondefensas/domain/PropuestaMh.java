package es.upm.dit.isst.tftback.gestiondefensas.domain;

import es.upm.dit.isst.tftback.common.domain.*;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

@Embeddable
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class PropuestaMh {

    @NotBlank
    @Size(max = 2000)
    private String justificacion;

    public PropuestaMh(String justificacion) {
        if (justificacion == null || justificacion.isBlank()) {
            throw new DomainRuleViolation("La justificacion de la MH es obligatoria.");
        }
        this.justificacion = justificacion;
    }
}
