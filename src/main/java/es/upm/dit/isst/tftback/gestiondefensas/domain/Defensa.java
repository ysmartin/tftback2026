package es.upm.dit.isst.tftback.gestiondefensas.domain;

import java.time.*;

import com.fasterxml.jackson.annotation.*;
import es.upm.dit.isst.tftback.common.domain.*;
import jakarta.persistence.*;
import jakarta.validation.*;
import jakarta.validation.constraints.*;
import lombok.*;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Defensa {

    @Id
    @GeneratedValue
    private Long defensaId;

    @Embedded
    @Valid
    @NotNull
    private TftRef tftRef;

    @NotNull
    private LocalTime horaPrevista;

    @NotNull
    @Enumerated(EnumType.STRING)
    private EstadoDefensa estado;

    @ManyToOne
    @JsonIgnore
    private SesionDefensa sesionDefensa;

    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore
    private Acta acta;

    public Defensa(TftRef tftRef, LocalTime horaPrevista) {
        if (horaPrevista == null) {
            throw new DomainRuleViolation("La hora prevista es obligatoria.");
        }
        this.tftRef = tftRef;
        this.horaPrevista = horaPrevista;
        estado = EstadoDefensa.PROGRAMADA;
    }

    void asignarSesion(SesionDefensa sesionDefensa) {
        this.sesionDefensa = sesionDefensa;
    }

    public void reprogramar(@NotNull LocalTime nuevaHora) {
        if (estado != EstadoDefensa.PROGRAMADA) {
            throw new InvalidStateTransition("Solo puede reprogramarse una defensa sin acta.");
        }
        horaPrevista = nuevaHora;
    }

    public TftRef getTftRef() {
        return tftRef;
    }

    public void registrarActaProvisional(float nota, String justificacionMh) {
        if (estado == EstadoDefensa.DEFINITIVA) {
            throw new InvalidStateTransition("Un acta definitiva no puede modificarse.");
        }
        if (acta == null) {
            acta = new Acta(nota, justificacionMh);
        } else {
            acta.registrar(nota, justificacionMh);
        }
        estado = EstadoDefensa.ACTA_PROVISIONAL;
    }

    public void firmarActa(@NotBlank String profesorId, @NotNull Tribunal tribunal) {
        if (estado == EstadoDefensa.DEFINITIVA) {
            throw new InvalidStateTransition("Un acta definitiva no admite nuevas firmas.");
        }
        if (acta == null) {
            throw new InvalidStateTransition("No existe un acta que firmar.");
        }
        acta.firmar(profesorId, tribunal);
    }

    public void elevarADefinitiva(ReglaMatriculaHonor reglaMatriculaHonor, int totalDefensas, int mhConcedidas) {
        if (estado == EstadoDefensa.DEFINITIVA) {
            return;
        }
        if (acta == null || !acta.tieneFirmasSuficientes()) {
            throw new InvalidStateTransition("El acta necesita dos o tres firmas para elevarse a definitiva.");
        }
        if (acta.getPropuestaMH() != null
                && reglaMatriculaHonor != null
                && !reglaMatriculaHonor.puedeConcederMh(totalDefensas, mhConcedidas)) {
            throw new DomainRuleViolation("No puede concederse una nueva matricula de honor en esta convocatoria.");
        }
        estado = EstadoDefensa.DEFINITIVA;
    }
}
