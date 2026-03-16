package es.upm.dit.isst.tftback.gestiondefensas.domain;

import es.upm.dit.isst.tftback.common.domain.*;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

@Embeddable
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@EqualsAndHashCode
public class CursoAcademico {

    @NotBlank
    private String codigo;

    public CursoAcademico(String codigo) {
        if (codigo == null || codigo.isBlank()) {
            throw new DomainRuleViolation("El curso academico es obligatorio.");
        }
        this.codigo = codigo;
    }
}
