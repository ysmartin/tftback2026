package es.upm.dit.isst.tftback.gestiontfts.application;

import org.springframework.stereotype.*;
import org.springframework.validation.annotation.*;

import es.upm.dit.isst.tftback.common.application.*;
import es.upm.dit.isst.tftback.gestiontfts.domain.*;
import jakarta.validation.constraints.*;

@Component
@Validated
public class TftApplicationSupport {

    private final TftRepository tftRepository;

    public TftApplicationSupport(TftRepository tftRepository) {
        this.tftRepository = tftRepository;
    }

    public Tft requireTft(@NotBlank String alumnoId, @NotBlank String planId) {
        return tftRepository.findById(tftId(alumnoId, planId))
                .orElseThrow(() -> new ResourceNotFoundException("No existe un TFT activo para el alumno y plan indicados."));
    }

    public TftId tftId(@NotBlank String alumnoId, @NotBlank String planId) {
        return new TftId(alumnoId, planId);
    }

    public ExpedienteSnapshot expediente(@NotBlank String alumnoId, @NotBlank String planId) {
        return new ExpedienteSnapshot(alumnoId, planId, true);
    }

    public MatriculaAnualSnapshot matricula(@NotBlank String alumnoId, @NotBlank String planId) {
        return new MatriculaAnualSnapshot(alumnoId, planId, "MVP", true);
    }

    public Idioma idioma(String languageTag) {
        return Idioma.fromLanguageTag(languageTag);
    }
}
