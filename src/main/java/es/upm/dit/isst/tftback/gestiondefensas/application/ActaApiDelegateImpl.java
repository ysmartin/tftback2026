package es.upm.dit.isst.tftback.gestiondefensas.application;

import org.springframework.http.*;
import org.springframework.stereotype.*;
import org.springframework.transaction.annotation.*;

import es.upm.dit.isst.tftback.common.application.*;
import es.upm.dit.isst.tftback.generated.gestiondefensas.api.*;
import es.upm.dit.isst.tftback.generated.gestiondefensas.model.*;
import es.upm.dit.isst.tftback.gestiondefensas.domain.*;

@Service
@Transactional
public class ActaApiDelegateImpl implements ActaApiDelegate {

    private final SesionDefensaRepository sesionDefensaRepository;
    private final GestionDefensasSupport support;
    private final ReglaMatriculaHonor reglaMatriculaHonor;

    public ActaApiDelegateImpl(
            SesionDefensaRepository sesionDefensaRepository,
            GestionDefensasSupport support,
            ReglaMatriculaHonor reglaMatriculaHonor) {
        this.sesionDefensaRepository = sesionDefensaRepository;
        this.support = support;
        this.reglaMatriculaHonor = reglaMatriculaHonor;
    }

    @Override
    public ResponseEntity<Void> anadirFirmaActa(Long convocatoriaId, Long sesionId, Long defensaId, String profesorId) {
        SesionDefensa sesionDefensa = support.requireSesion(convocatoriaId, sesionId);
        Defensa defensa = support.requireDefensa(sesionDefensa, defensaId);
        defensa.firmarActa(
                RequestValidations.requireText(profesorId, "El profesor firmante es obligatorio."),
                sesionDefensa.getTribunal());
        sesionDefensaRepository.save(sesionDefensa);
        return ResponseEntity.noContent().build();
    }

    @Override
    @Transactional(readOnly = true)
    public ResponseEntity<Acta> consultarActa(Long convocatoriaId, Long sesionId, Long defensaId) {
        Defensa defensa = support.requireDefensa(support.requireSesion(convocatoriaId, sesionId), defensaId);
        return ResponseEntity.ok(support.requireActa(defensa));
    }

    @Override
    public ResponseEntity<Void> elevarActaADefinitiva(Long convocatoriaId, Long sesionId, Long defensaId) {
        SesionDefensa sesionDefensa = support.requireSesion(convocatoriaId, sesionId);
        Defensa defensa = support.requireDefensa(sesionDefensa, defensaId);
        defensa.elevarADefinitiva(
                reglaMatriculaHonor,
                support.totalDefensas(convocatoriaId),
                support.mhConcedidas(convocatoriaId));
        // TODO integrar el envio real a Actas UPM cuando exista el adaptador externo.
        sesionDefensaRepository.save(sesionDefensa);
        return ResponseEntity.noContent().build();
    }

    @Override
    public ResponseEntity<Acta> registrarActaProvisional(
            Long convocatoriaId,
            Long sesionId,
            Long defensaId,
            RegistrarActaProvisionalRequest registrarActaProvisionalRequest) {
        RequestValidations.requireNonNull(registrarActaProvisionalRequest, "El acta provisional es obligatoria.");
        SesionDefensa sesionDefensa = support.requireSesion(convocatoriaId, sesionId);
        Defensa defensa = support.requireDefensa(sesionDefensa, defensaId);
        defensa.registrarActaProvisional(
                RequestValidations.requireNonNull(
                        registrarActaProvisionalRequest.getNota(),
                        "La nota es obligatoria."),
                registrarActaProvisionalRequest.getPropuestaMH() == null
                        ? null
                        : registrarActaProvisionalRequest.getPropuestaMH().getJustificacion());
        sesionDefensaRepository.save(sesionDefensa);
        return ResponseEntity.ok(defensa.getActa());
    }
}
