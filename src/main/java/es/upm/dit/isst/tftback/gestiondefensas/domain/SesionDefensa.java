package es.upm.dit.isst.tftback.gestiondefensas.domain;

import java.time.*;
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
public class SesionDefensa {

    @Id
    @GeneratedValue
    private Long sesionId;

    @ManyToOne
    @NotNull
    @JsonIgnore
    private Convocatoria convocatoria;

    @NotNull
    private LocalDate fechaCelebracion;

    @Embedded
    @Valid
    @NotNull
    private Tribunal tribunal;

    @OneToMany(mappedBy = "sesionDefensa", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore
    private List<Defensa> defensas = new ArrayList<>();

    private SesionDefensa(Convocatoria convocatoria, LocalDate fechaCelebracion, Tribunal tribunal) {
        if (convocatoria == null) {
            throw new DomainRuleViolation("La convocatoria es obligatoria.");
        }
        if (fechaCelebracion == null) {
            throw new DomainRuleViolation("La fecha de celebracion es obligatoria.");
        }
        this.convocatoria = convocatoria;
        this.fechaCelebracion = fechaCelebracion;
        this.tribunal = tribunal;
    }

    public static SesionDefensa programar(
            Convocatoria convocatoria,
            LocalDate fechaCelebracion,
            Tribunal tribunal,
            CalendarioAcademico calendarioAcademico) {
        if (calendarioAcademico != null) {
            if (!calendarioAcademico.programacionAbierta(convocatoria)) {
                throw new DomainRuleViolation("La programacion de defensas no esta abierta para la convocatoria.");
            }
            if (!calendarioAcademico.esFechaSesionValida(convocatoria, fechaCelebracion)) {
                throw new DomainRuleViolation("La fecha de la sesion no es valida segun el calendario academico.");
            }
        }
        return new SesionDefensa(convocatoria, fechaCelebracion, tribunal);
    }

    public Defensa programarDefensa(TftRef tftRef, LocalTime horaPrevista) {
        if (defensas.stream().anyMatch(defensa -> defensa.getTftRef().equals(tftRef))) {
            throw new InvalidStateTransition("Ese TFT ya esta programado en la sesion.");
        }
        Defensa defensa = new Defensa(tftRef, horaPrevista);
        defensa.asignarSesion(this);
        defensas.add(defensa);
        return defensa;
    }
}
