package es.upm.dit.isst.tftback.gestiontfts.domain;

import java.io.*;

import es.upm.dit.isst.tftback.common.domain.*;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

@Embeddable
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@EqualsAndHashCode
public class TftId implements Serializable {

    @NotBlank
    private String alumnoId;

    @NotBlank
    private String planId;

    public TftId(String alumnoId, String planId) {
        if (alumnoId == null || alumnoId.isBlank()) {
            throw new DomainRuleViolation("El identificador del alumno es obligatorio.");
        }
        if (planId == null || planId.isBlank()) {
            throw new DomainRuleViolation("El identificador del plan es obligatorio.");
        }
        this.alumnoId = alumnoId;
        this.planId = planId;
    }

    public String getAlumnoId() {
        return alumnoId;
    }

    public String getPlanId() {
        return planId;
    }
}
