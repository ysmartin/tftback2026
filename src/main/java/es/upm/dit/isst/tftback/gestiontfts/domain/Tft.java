package es.upm.dit.isst.tftback.gestiontfts.domain;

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
public class Tft {

    @Getter(AccessLevel.NONE)
    @EmbeddedId
    @Valid
    private TftId id;

    @NotBlank
    private String tutorId;

    @NotNull
    @Enumerated(EnumType.STRING)
    private EstadoTft estado;

    @NotNull
    @Enumerated(EnumType.STRING)
    private Idioma idiomaMemoria;

    @Embedded
    @Valid
    private MemoriaTft memoria;

    @ElementCollection
    @OrderColumn
    private List<ResolucionCoa> resoluciones = new ArrayList<>();

    private Tft(TftId id, String tutorId, Idioma idiomaMemoria) {
        if (tutorId == null || tutorId.isBlank()) {
            throw new DomainRuleViolation("El identificador del tutor es obligatorio.");
        }
        this.id = id;
        this.tutorId = tutorId;
        this.idiomaMemoria = Objects.requireNonNull(idiomaMemoria, "El idioma es obligatorio.");
        estado = EstadoTft.SOLICITADO;
    }

    public static Tft solicitarInscripcion(
            TftId id,
            String tutorId,
            Idioma idiomaMemoria,
            ReglaRequisitosInscripcion reglaRequisitos,
            ExpedienteSnapshot expediente,
            MatriculaAnualSnapshot matricula) {
        if (reglaRequisitos != null && !reglaRequisitos.validar(expediente, matricula, id.getPlanId())) {
            throw new DomainRuleViolation("El alumno no cumple los requisitos para solicitar la inscripcion.");
        }
        return new Tft(id, tutorId, idiomaMemoria);
    }

    public void tutorAceptar() {
        requireEstado(EstadoTft.SOLICITADO, "Solo puede aceptarse un TFT solicitado.");
        estado = EstadoTft.TUTOR_ACEPTADO;
    }

    public void tutorDenegar(@NotBlank String motivo) {
        requireEstado(EstadoTft.SOLICITADO, "Solo puede denegarse un TFT solicitado.");
        if (motivo == null || motivo.isBlank()) {
            throw new DomainRuleViolation("El motivo es obligatorio cuando el tutor deniega.");
        }
        estado = EstadoTft.TUTOR_DENEGADO;
    }

    public void registrarResolucionCoaInscripcion(@NotNull DecisionCoa decision, String motivo, @NotNull LocalDate fecha) {
        requireEstado(EstadoTft.TUTOR_ACEPTADO, "La COA solo puede resolver la inscripcion tras la aceptacion del tutor.");
        registrarResolucion(TipoTramiteCoa.INSCRIPCION, decision, motivo, fecha);
        estado = decision == DecisionCoa.APROBADA ? EstadoTft.COA_APROBADO : EstadoTft.COA_DENEGADO;
    }

    public void depositarMemoria(@NotBlank String uriDocumento, @NotNull Idioma idioma) {
        if (estado != EstadoTft.COA_APROBADO) {
            throw new InvalidStateTransition("Solo puede depositarse la memoria tras la aprobacion COA.");
        }
        memoria = new MemoriaTft(uriDocumento);
        idiomaMemoria = idioma;
        estado = EstadoTft.MEMORIA_DEPOSITADA;
    }

    public void invalidarMemoria(@NotBlank String motivo) {
        if (memoria == null || !memoria.estaVigente()) {
            throw new InvalidStateTransition("No existe una memoria vigente que invalidar.");
        }
        if (estado != EstadoTft.MEMORIA_DEPOSITADA && estado != EstadoTft.DEFENSA_SOLICITADA) {
            throw new InvalidStateTransition("La memoria solo puede invalidarse tras su deposito.");
        }
        memoria.invalidar(motivo);
        estado = EstadoTft.COA_APROBADO;
    }

    public void solicitarDefensa() {
        requireEstado(EstadoTft.MEMORIA_DEPOSITADA, "Solo puede solicitarse defensa con memoria depositada.");
        if (memoria == null || !memoria.estaVigente()) {
            throw new InvalidStateTransition("La memoria debe estar vigente para solicitar la defensa.");
        }
        estado = EstadoTft.DEFENSA_SOLICITADA;
    }

    public void registrarResolucionCoaDefensa(
            @NotNull DecisionCoa decision,
            String motivo,
            @NotNull LocalDate fecha,
            ReglaRequisitosDefensa reglaRequisitos,
            ExpedienteSnapshot expediente,
            MatriculaAnualSnapshot matricula) {
        requireEstado(EstadoTft.DEFENSA_SOLICITADA, "La COA solo puede resolver la defensa si ha sido solicitada.");
        if (decision == DecisionCoa.APROBADA && reglaRequisitos != null
                && !reglaRequisitos.validar(expediente, matricula, id.getPlanId())) {
            throw new DomainRuleViolation("El alumno no cumple los requisitos para defender el TFT.");
        }
        registrarResolucion(TipoTramiteCoa.DEFENSA, decision, motivo, fecha);
        if (decision == DecisionCoa.DENEGADA) {
            if (memoria == null || !memoria.estaVigente()) {
                throw new InvalidStateTransition("La denegacion de defensa requiere una memoria vigente.");
            }
            memoria.invalidar(motivo == null || motivo.isBlank() ? "Defensa denegada por la COA." : motivo);
            estado = EstadoTft.COA_APROBADO;
            return;
        }
        estado = EstadoTft.DEFENSA_SOLICITADA;
    }

    private void registrarResolucion(TipoTramiteCoa tramite, DecisionCoa decision, String motivo, LocalDate fecha) {
        if (decision == null) {
            throw new DomainRuleViolation("La decision es obligatoria.");
        }
        if (fecha == null) {
            throw new DomainRuleViolation("La fecha es obligatoria.");
        }
        resoluciones.add(new ResolucionCoa(tramite, decision, motivo, fecha));
    }

    private void requireEstado(EstadoTft esperado, String mensaje) {
        if (estado != esperado) {
            throw new InvalidStateTransition(mensaje);
        }
    }

    @JsonIgnore
    public TftId getId() {
        return id;
    }

    public String getAlumnoId() {
        return id == null ? null : id.getAlumnoId();
    }

    public String getPlanId() {
        return id == null ? null : id.getPlanId();
    }
}
