package es.upm.dit.isst.tftback.gestiondefensas.application;

import java.net.*;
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
public class SesionDefensaApiDelegateImpl implements SesionDefensaApiDelegate {

    private final SesionDefensaRepository sesionDefensaRepository;
    private final GestionDefensasSupport support;
    private final CalendarioAcademico calendarioAcademico;

    public SesionDefensaApiDelegateImpl(
            SesionDefensaRepository sesionDefensaRepository,
            GestionDefensasSupport support,
            CalendarioAcademico calendarioAcademico) {
        this.sesionDefensaRepository = sesionDefensaRepository;
        this.support = support;
        this.calendarioAcademico = calendarioAcademico;
    }

    @Override
    @Transactional(readOnly = true)
    public ResponseEntity<SesionDefensa> consultarSesionDefensa(Long convocatoriaId, Long sesionId) {
        return ResponseEntity.ok(support.requireSesion(convocatoriaId, sesionId));
    }

    @Override
    @Transactional(readOnly = true)
    public ResponseEntity<List<SesionDefensa>> listarSesionesDefensa(Long convocatoriaId) {
        support.requireConvocatoria(convocatoriaId);
        return ResponseEntity.ok(sesionDefensaRepository.findByConvocatoriaConvocatoriaId(convocatoriaId));
    }

    @Override
    public ResponseEntity<SesionDefensa> programarSesionDefensa(
            Long convocatoriaId,
            ProgramarSesionDefensaRequest programarSesionDefensaRequest) {
        Convocatoria convocatoria = support.requireConvocatoria(convocatoriaId);
        SesionDefensa sesionDefensa = SesionDefensa.programar(
                convocatoria,
            programarSesionDefensaRequest.getFechaCelebracion(),
            programarSesionDefensaRequest.getTribunal(),
                calendarioAcademico);
        // TODO validar limites y solapes de defensas por sesion cuando se aborde el siguiente MVP.
        sesionDefensaRepository.saveAndFlush(sesionDefensa);
        return ResponseEntity
                .created(URI.create("/api-web-tft/convocatorias/" + convocatoriaId + "/sesiones-defensa/" + sesionDefensa.getSesionId()))
                .body(sesionDefensa);
    }
}
