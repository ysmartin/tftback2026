package es.upm.dit.isst.tftback.gestiontfts.application;

import java.time.*;

import org.springframework.http.*;
import org.springframework.stereotype.*;
import org.springframework.transaction.annotation.*;

import es.upm.dit.isst.tftback.common.application.*;
import es.upm.dit.isst.tftback.generated.gestiontfts.api.*;
import es.upm.dit.isst.tftback.generated.gestiontfts.model.*;
import es.upm.dit.isst.tftback.gestiontfts.domain.*;

@Service
@Transactional
public class DecisionApiDelegateImpl implements DecisionApiDelegate {

    private final TftRepository tftRepository;
    private final TftApplicationSupport support;
    private final ReglaRequisitosDefensa reglaRequisitosDefensa;

    public DecisionApiDelegateImpl(
            TftRepository tftRepository,
            TftApplicationSupport support,
            ReglaRequisitosDefensa reglaRequisitosDefensa) {
        this.tftRepository = tftRepository;
        this.support = support;
        this.reglaRequisitosDefensa = reglaRequisitosDefensa;
    }

    @Override
    public ResponseEntity<Void> registrarDecisionTutor(
            String alumnoId,
            String planId,
            RegistrarDecisionTutorRequest registrarDecisionTutorRequest) {
        RequestValidations.requireNonNull(registrarDecisionTutorRequest, "La decision del tutor es obligatoria.");
        Tft tft = support.requireTft(alumnoId, planId);
        switch (registrarDecisionTutorRequest.getDecision()) {
            case ACEPTAR -> tft.tutorAceptar();
            case DENEGAR -> tft.tutorDenegar(RequestValidations.requireText(
                    registrarDecisionTutorRequest.getMotivo(),
                    "El motivo es obligatorio cuando el tutor deniega."));
        }
        tftRepository.save(tft);
        return ResponseEntity.noContent().build();
    }

    @Override
    public ResponseEntity<Void> registrarResolucionCoaDefensa(
            String alumnoId,
            String planId,
            RegistrarResolucionCoaDefensaRequest registrarResolucionCoaDefensaRequest) {
        RequestValidations.requireNonNull(
                registrarResolucionCoaDefensaRequest,
                "La resolucion de defensa es obligatoria.");
        Tft tft = support.requireTft(alumnoId, planId);
        tft.registrarResolucionCoaDefensa(
                DecisionCoa.valueOf(registrarResolucionCoaDefensaRequest.getDecision().getValue()),
                registrarResolucionCoaDefensaRequest.getMotivo(),
                LocalDate.now(),
                reglaRequisitosDefensa,
                support.expediente(alumnoId, planId),
                support.matricula(alumnoId, planId));
        tftRepository.save(tft);
        return ResponseEntity.noContent().build();
    }

    @Override
    public ResponseEntity<Void> registrarResolucionCoaInscripcion(
            String alumnoId,
            String planId,
            RegistrarResolucionCoaInscripcionRequest registrarResolucionCoaInscripcionRequest) {
        RequestValidations.requireNonNull(
                registrarResolucionCoaInscripcionRequest,
                "La resolucion de inscripcion es obligatoria.");
        Tft tft = support.requireTft(alumnoId, planId);
        tft.registrarResolucionCoaInscripcion(
                DecisionCoa.valueOf(registrarResolucionCoaInscripcionRequest.getDecision().getValue()),
                registrarResolucionCoaInscripcionRequest.getMotivo(),
                LocalDate.now());
        tftRepository.save(tft);
        return ResponseEntity.noContent().build();
    }
}
