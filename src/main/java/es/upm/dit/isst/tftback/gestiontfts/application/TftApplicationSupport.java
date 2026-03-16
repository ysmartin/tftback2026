package es.upm.dit.isst.tftback.gestiontfts.application;

import org.springframework.stereotype.*;

import es.upm.dit.isst.tftback.common.application.*;
import es.upm.dit.isst.tftback.gestiontfts.domain.*;

@Component
public class TftApplicationSupport {

    private final TftRepository tftRepository;

    public TftApplicationSupport(TftRepository tftRepository) {
        this.tftRepository = tftRepository;
    }

    public Tft requireTft(String alumnoId, String planId) {
        return tftRepository.findById(tftId(alumnoId, planId))
                .orElseThrow(() -> new ResourceNotFoundException("No existe un TFT activo para el alumno y plan indicados."));
    }

    public TftId tftId(String alumnoId, String planId) {
        return new TftId(
                RequestValidations.requireText(alumnoId, "El identificador del alumno es obligatorio."),
                RequestValidations.requireText(planId, "El identificador del plan es obligatorio."));
    }

    public ExpedienteSnapshot expediente(String alumnoId, String planId) {
        return new ExpedienteSnapshot(alumnoId, planId, true);
    }

    public MatriculaAnualSnapshot matricula(String alumnoId, String planId) {
        return new MatriculaAnualSnapshot(alumnoId, planId, "MVP", true);
    }

    public Idioma idioma(String languageTag) {
        return Idioma.fromLanguageTag(languageTag);
    }
}
