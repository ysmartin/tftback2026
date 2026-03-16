package es.upm.dit.isst.tftback.gestiontfts.domain;

import java.time.*;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

@Embeddable
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ResolucionCoa {

    @NotNull
    @Enumerated(EnumType.STRING)
    private TipoTramiteCoa tramite;

    @NotNull
    @Enumerated(EnumType.STRING)
    private DecisionCoa decision;

    private String motivo;

    @NotNull
    private LocalDate fecha;

    public ResolucionCoa(TipoTramiteCoa tramite, DecisionCoa decision, String motivo, LocalDate fecha) {
        this.tramite = tramite;
        this.decision = decision;
        this.motivo = motivo == null ? "" : motivo;
        this.fecha = fecha;
    }
}
