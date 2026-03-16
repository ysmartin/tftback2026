package es.upm.dit.isst.tftback.gestiondefensas.domain;

import java.util.*;

import com.fasterxml.jackson.annotation.*;
import es.upm.dit.isst.tftback.common.domain.*;
import jakarta.persistence.*;
import jakarta.validation.*;
import jakarta.validation.constraints.*;
import lombok.*;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Acta {

    @Id
    @GeneratedValue
    @JsonIgnore
    private Long actaId;

    @DecimalMin("0.0")
    @DecimalMax("10.0")
    private Float nota;

    @Embedded
    @Valid
    private PropuestaMh propuestaMH;

    @ElementCollection
    private Set<String> firmantes = new LinkedHashSet<>();

    @OneToOne(mappedBy = "acta")
    @JsonIgnore
    private Defensa defensa;

    public Acta(float nota, String justificacionMh) {
        registrar(nota, justificacionMh);
    }

    public void registrar(float nota, String justificacionMh) {
        validarNota(nota);
        this.nota = nota;
        if (justificacionMh == null || justificacionMh.isBlank()) {
            propuestaMH = null;
            return;
        }
        if (nota < 9.0f) {
            throw new DomainRuleViolation("Solo puede proponerse MH con nota mayor o igual a 9.0.");
        }
        propuestaMH = new PropuestaMh(justificacionMh);
    }

    public void firmar(@NotBlank String profesorId, @NotNull Tribunal tribunal) {
        if (!tribunal.incluye(profesorId)) {
            throw new DomainRuleViolation("Solo pueden firmar miembros del tribunal.");
        }
        if (firmantes.contains(profesorId)) {
            return;
        }
        if (firmantes.size() >= 3) {
            throw new InvalidStateTransition("Un acta no puede tener mas de tres firmas.");
        }
        firmantes.add(profesorId);
    }

    public boolean tieneFirmasSuficientes() {
        return firmantes.size() == 2 || firmantes.size() == 3;
    }

    public PropuestaMh getPropuestaMH() {
        return propuestaMH;
    }

    private void validarNota(float nota) {
        if (nota < 0.0f || nota > 10.0f) {
            throw new DomainRuleViolation("La nota debe estar entre 0 y 10.");
        }
    }
}
