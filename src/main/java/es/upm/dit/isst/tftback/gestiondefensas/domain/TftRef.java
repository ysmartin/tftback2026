package es.upm.dit.isst.tftback.gestiondefensas.domain;

import es.upm.dit.isst.tftback.common.domain.*;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

@Embeddable
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@EqualsAndHashCode
public class TftRef {

    @NotBlank
    private String alumnoId;

    @NotBlank
    private String planId;

    public TftRef(String alumnoId, String planId) {
        if (alumnoId == null || alumnoId.isBlank()) {
            throw new DomainRuleViolation("El identificador del alumno es obligatorio.");
        }
        if (planId == null || planId.isBlank()) {
            throw new DomainRuleViolation("El identificador del plan es obligatorio.");
        }
        this.alumnoId = alumnoId;
        this.planId = planId;
    }
}
