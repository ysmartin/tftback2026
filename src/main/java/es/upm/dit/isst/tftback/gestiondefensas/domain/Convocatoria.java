package es.upm.dit.isst.tftback.gestiondefensas.domain;

import es.upm.dit.isst.tftback.common.domain.*;
import jakarta.persistence.*;
import jakarta.validation.*;
import jakarta.validation.constraints.*;
import lombok.*;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Convocatoria {

    @Id
    @GeneratedValue
    private Long convocatoriaId;

    @NotBlank
    private String planId;

    @Embedded
    @Valid
    @NotNull
    private CursoAcademico cursoAcademico;

    @NotBlank
    private String mes;

    public Convocatoria(String planId, CursoAcademico cursoAcademico, String mes) {
        if (planId == null || planId.isBlank()) {
            throw new DomainRuleViolation("El plan de estudios es obligatorio.");
        }
        if (mes == null || mes.isBlank()) {
            throw new DomainRuleViolation("El mes de la convocatoria es obligatorio.");
        }
        this.planId = planId;
        this.cursoAcademico = cursoAcademico;
        this.mes = mes;
    }
}
