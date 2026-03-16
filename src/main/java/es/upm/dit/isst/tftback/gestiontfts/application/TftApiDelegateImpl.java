package es.upm.dit.isst.tftback.gestiontfts.application;

import java.net.*;
import java.util.*;

import org.springframework.http.*;
import org.springframework.stereotype.*;
import org.springframework.transaction.annotation.*;

import es.upm.dit.isst.tftback.common.application.*;
import es.upm.dit.isst.tftback.common.domain.*;
import es.upm.dit.isst.tftback.generated.gestiontfts.api.*;
import es.upm.dit.isst.tftback.generated.gestiontfts.model.*;
import es.upm.dit.isst.tftback.gestiontfts.domain.*;

@Service
@Transactional
public class TftApiDelegateImpl implements TftApiDelegate {

    private final TftRepository tftRepository;
    private final TftApplicationSupport support;
    private final ReglaRequisitosInscripcion reglaRequisitosInscripcion;

    public TftApiDelegateImpl(
            TftRepository tftRepository,
            TftApplicationSupport support,
            ReglaRequisitosInscripcion reglaRequisitosInscripcion) {
        this.tftRepository = tftRepository;
        this.support = support;
        this.reglaRequisitosInscripcion = reglaRequisitosInscripcion;
    }

    @Override
    @Transactional(readOnly = true)
    public ResponseEntity<Tft> consultarTft(String alumnoId, String planId) {
        return ResponseEntity.ok(support.requireTft(alumnoId, planId));
    }

    @Override
    public ResponseEntity<Tft> solicitarInscripcionTft(
            String alumnoId,
            String planId,
            SolicitarInscripcionTftRequest solicitarInscripcionTftRequest) {
        RequestValidations.requireNonNull(solicitarInscripcionTftRequest, "La solicitud es obligatoria.");
        Idioma idioma = support.idioma(solicitarInscripcionTftRequest.getIdiomaMemoria());
        TftId id = support.tftId(alumnoId, planId);

        Optional<Tft> existing = tftRepository.findById(id);
        if (existing.isPresent()) {
            Tft current = existing.get();
            if (Objects.equals(current.getTutorId(), solicitarInscripcionTftRequest.getTutorId())
                    && current.getIdiomaMemoria() == idioma) {
                return ResponseEntity.ok(current);
            }
            throw new InvalidStateTransition("Ya existe un TFT activo distinto para el alumno y plan indicados.");
        }

        Tft created = Tft.solicitarInscripcion(
                id,
                RequestValidations.requireText(
                        solicitarInscripcionTftRequest.getTutorId(),
                        "El identificador del tutor es obligatorio."),
                idioma,
                reglaRequisitosInscripcion,
                support.expediente(alumnoId, planId),
                support.matricula(alumnoId, planId));
        tftRepository.save(created);
        return ResponseEntity
                .created(URI.create("/api-web-tft/alumnos/" + alumnoId + "/planes-estudio/" + planId + "/tft"))
                .body(created);
    }
}
