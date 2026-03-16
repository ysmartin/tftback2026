package es.upm.dit.isst.tftback.gestiondefensas.application;

import java.net.*;
import java.time.*;
import java.util.*;

import org.springframework.http.*;
import org.springframework.stereotype.*;
import org.springframework.transaction.annotation.*;

import es.upm.dit.isst.tftback.common.application.*;
import es.upm.dit.isst.tftback.generated.gestiondefensas.api.*;
import es.upm.dit.isst.tftback.generated.gestiondefensas.model.*;
import es.upm.dit.isst.tftback.gestiondefensas.domain.*;

@Service
@Transactional
public class DefensaApiDelegateImpl implements DefensaApiDelegate {

    private final SesionDefensaRepository sesionDefensaRepository;
    private final GestionDefensasSupport support;

    public DefensaApiDelegateImpl(SesionDefensaRepository sesionDefensaRepository, GestionDefensasSupport support) {
        this.sesionDefensaRepository = sesionDefensaRepository;
        this.support = support;
    }

    @Override
    public ResponseEntity<Defensa> anadirDefensa(
            Long convocatoriaId,
            Long sesionId,
            AnadirDefensaRequest anadirDefensaRequest) {
        RequestValidations.requireNonNull(anadirDefensaRequest, "La defensa es obligatoria.");
        SesionDefensa sesionDefensa = support.requireSesion(convocatoriaId, sesionId);
        TftRef tftRef = RequestValidations.requireNonNull(
                anadirDefensaRequest.getTftRef(),
                "La referencia al TFT es obligatoria.");
        sesionDefensa.programarDefensa(
                tftRef,
                RequestValidations.requireNonNull(
                        anadirDefensaRequest.getHoraPrevista(),
                        "La hora prevista es obligatoria."));
        // TODO validar solapes horarios y restricciones de composicion de sesion en una iteracion posterior.
        sesionDefensaRepository.saveAndFlush(sesionDefensa);
        Defensa defensa = support.requireDefensa(support.requireSesion(convocatoriaId, sesionId), tftRef);
        return ResponseEntity
                .created(URI.create(
                        "/api-web-tft/convocatorias/" + convocatoriaId + "/sesiones-defensa/" + sesionId
                                + "/defensas/" + defensa.getDefensaId()))
                .body(defensa);
    }

    @Override
    @Transactional(readOnly = true)
    public ResponseEntity<Defensa> consultarDefensa(Long convocatoriaId, Long sesionId, Long defensaId) {
        return ResponseEntity.ok(support.requireDefensa(support.requireSesion(convocatoriaId, sesionId), defensaId));
    }

    @Override
    @Transactional(readOnly = true)
    public ResponseEntity<List<Defensa>> listarDefensas(Long convocatoriaId, Long sesionId) {
        return ResponseEntity.ok(support.requireSesion(convocatoriaId, sesionId).getDefensas());
    }

    @Override
    public ResponseEntity<Defensa> reprogramarDefensa(
            Long convocatoriaId,
            Long sesionId,
            Long defensaId,
            LocalTime body) {
        Defensa defensa = support.requireDefensa(support.requireSesion(convocatoriaId, sesionId), defensaId);
        defensa.reprogramar(RequestValidations.requireNonNull(body, "La nueva hora es obligatoria."));
        return ResponseEntity.ok(defensa);
    }
}
