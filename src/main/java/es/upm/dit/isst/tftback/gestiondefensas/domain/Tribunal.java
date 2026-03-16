package es.upm.dit.isst.tftback.gestiondefensas.domain;

import java.util.*;
import java.util.stream.*;

import es.upm.dit.isst.tftback.common.domain.*;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

@Embeddable
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Tribunal {

    @NotBlank
    private String presidenteId;

    @NotBlank
    private String secretarioId;

    @NotBlank
    private String vocalId;

    @NotBlank
    private String suplenteId;

    public Tribunal(String presidenteId, String secretarioId, String vocalId, String suplenteId) {
        this.presidenteId = requireId(presidenteId, "El presidente es obligatorio.");
        this.secretarioId = requireId(secretarioId, "El secretario es obligatorio.");
        this.vocalId = requireId(vocalId, "El vocal es obligatorio.");
        this.suplenteId = requireId(suplenteId, "El suplente es obligatorio.");
        if (Stream.of(this.presidenteId, this.secretarioId, this.vocalId, this.suplenteId).distinct().count() != 4) {
            throw new DomainRuleViolation("Los miembros del tribunal deben ser distintos.");
        }
    }

    private String requireId(String id, String mensaje) {
        if (id == null || id.isBlank()) {
            throw new DomainRuleViolation(mensaje);
        }
        return id;
    }

    // TODO mover a la capa de aplicacion las validaciones de entrada que no sean invariantes del dominio.
    public String miembro(RolTribunal rol) {
        return switch (rol) {
            case PRESIDENTE -> presidenteId;
            case SECRETARIO -> secretarioId;
            case VOCAL -> vocalId;
            case SUPLENTE -> suplenteId;
        };
    }

    // TODO valorar una representacion persistente basada en Map<RolTribunal, String> si compensa la complejidad extra en JPA.
    public Map<RolTribunal, String> miembrosPorRol() {
        Map<RolTribunal, String> miembros = new EnumMap<>(RolTribunal.class);
        miembros.put(RolTribunal.PRESIDENTE, presidenteId);
        miembros.put(RolTribunal.SECRETARIO, secretarioId);
        miembros.put(RolTribunal.VOCAL, vocalId);
        miembros.put(RolTribunal.SUPLENTE, suplenteId);
        return Collections.unmodifiableMap(miembros);
    }

    public boolean incluye(String profesorId) {
        return presidenteId.equals(profesorId)
                || secretarioId.equals(profesorId)
                || vocalId.equals(profesorId)
                || suplenteId.equals(profesorId);
    }
}
