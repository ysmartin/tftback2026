package es.upm.dit.isst.tftback.gestionofertas.application;

import java.net.*;
import java.util.*;

import org.springframework.http.*;
import org.springframework.stereotype.*;
import org.springframework.transaction.annotation.*;

import es.upm.dit.isst.tftback.common.application.*;
import es.upm.dit.isst.tftback.generated.gestionofertas.api.*;
import es.upm.dit.isst.tftback.generated.gestionofertas.model.*;
import es.upm.dit.isst.tftback.gestionofertas.domain.*;

@Service
@Transactional
public class OfertaApiDelegateImpl implements OfertaApiDelegate {

    private final OfertaRepository ofertaRepository;

    public OfertaApiDelegateImpl(OfertaRepository ofertaRepository) {
        this.ofertaRepository = ofertaRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public ResponseEntity<OfertaTft> consultarOferta(Long ofertaId) {
        return ResponseEntity.ok(requireOferta(ofertaId));
    }

    @Override
    public ResponseEntity<OfertaTft> editarOferta(Long ofertaId, EditarOfertaRequest editarOfertaRequest) {
        RequestValidations.requireNonNull(editarOfertaRequest, "La edicion de oferta es obligatoria.");
        OfertaTft oferta = requireOferta(ofertaId);

        if (oferta instanceof OfertaProfesor ofertaProfesor) {
            boolean compatible = editarOfertaRequest.getTitulo() != null
                    || editarOfertaRequest.getTema() != null
                    || editarOfertaRequest.getObjetivos() != null;
            if (!compatible) {
                throw new ApplicationValidationException("La peticion no contiene campos editables para una oferta de profesor.");
            }
            ofertaProfesor.editar(
                    editarOfertaRequest.getTitulo(),
                    editarOfertaRequest.getTema(),
                    editarOfertaRequest.getObjetivos());
        } else if (oferta instanceof OfertaAlumno ofertaAlumno) {
            boolean compatible = editarOfertaRequest.getTitulo() != null
                    || editarOfertaRequest.getResumen() != null
                    || editarOfertaRequest.getDisponibilidad() != null
                    || editarOfertaRequest.getBreveCV() != null;
            if (!compatible) {
                throw new ApplicationValidationException("La peticion no contiene campos editables para una oferta de alumno.");
            }
            ofertaAlumno.editar(
                    editarOfertaRequest.getTitulo(),
                    editarOfertaRequest.getResumen(),
                    editarOfertaRequest.getDisponibilidad(),
                    editarOfertaRequest.getBreveCV());
        }

        ofertaRepository.save(oferta);
        return ResponseEntity.ok(oferta);
    }

    @Override
    @Transactional(readOnly = true)
    public ResponseEntity<List<OfertaTft>> listarOfertas(String planId, String tipo) {
        validateTipoFiltro(tipo);
        List<OfertaTft> ofertas = ofertaRepository.findAll().stream()
                .filter(oferta -> planId == null || Objects.equals(oferta.getPlanId(), planId))
                .filter(oferta -> tipo == null || Objects.equals(oferta.getTipo(), tipo))
                .toList();
        return ResponseEntity.ok(ofertas);
    }

    @Override
    public ResponseEntity<OfertaTft> publicarOferta(PublicarOfertaRequest publicarOfertaRequest) {
        RequestValidations.requireNonNull(publicarOfertaRequest, "La oferta es obligatoria.");
        OfertaTft oferta = crearOferta(publicarOfertaRequest);
        ofertaRepository.save(oferta);
        return ResponseEntity
                .created(URI.create("/api-web-tft/ofertas/" + oferta.getOfertaId()))
                .body(oferta);
    }

    @Override
    public ResponseEntity<Void> retirarOferta(Long ofertaId) {
        OfertaTft oferta = requireOferta(ofertaId);
        oferta.retirar();
        ofertaRepository.save(oferta);
        return ResponseEntity.noContent().build();
    }

    private OfertaTft requireOferta(Long ofertaId) {
        return ofertaRepository.findById(ofertaId)
                .orElseThrow(() -> new ResourceNotFoundException("No existe la oferta indicada."));
    }

    private OfertaTft crearOferta(PublicarOfertaRequest request) {
        boolean tieneCamposProfesor = request.getTema() != null || request.getObjetivos() != null;
        boolean tieneCamposAlumno = request.getResumen() != null
                || request.getDisponibilidad() != null
                || request.getBreveCV() != null;

        PublicarOfertaRequest.TipoEnum tipo = request.getTipo();
        if (tipo == null) {
            throw new BadRequestException("El campo tipo es obligatorio.");
        }

        return switch (tipo) {
            case PROFESOR -> {
                if (tieneCamposAlumno) {
                    throw new ApplicationValidationException(
                            "Una oferta de profesor no puede incluir campos propios de alumno.");
                }
                yield new OfertaProfesor(
                        RequestValidations.requireText(request.getPlanId(), "El plan de estudios es obligatorio."),
                        RequestValidations.requireText(
                                request.getPublicadoPorId(),
                                "El identificador del publicador es obligatorio."),
                        RequestValidations.requireText(request.getTitulo(), "El titulo es obligatorio."),
                        request.getTema(),
                        request.getObjetivos());
            }
            case ALUMNO -> {
                if (tieneCamposProfesor) {
                    throw new ApplicationValidationException(
                            "Una oferta de alumno no puede incluir campos propios de profesor.");
                }
                yield new OfertaAlumno(
                        RequestValidations.requireText(request.getPlanId(), "El plan de estudios es obligatorio."),
                        RequestValidations.requireText(
                                request.getPublicadoPorId(),
                                "El identificador del publicador es obligatorio."),
                        RequestValidations.requireText(request.getTitulo(), "El titulo es obligatorio."),
                        request.getResumen(),
                        request.getDisponibilidad(),
                        request.getBreveCV());
            }
        };
    }

    private void validateTipoFiltro(String tipo) {
        if (tipo == null) {
            return;
        }
        if (!"PROFESOR".equals(tipo) && !"ALUMNO".equals(tipo)) {
            throw new BadRequestException("El parametro tipo debe ser PROFESOR o ALUMNO.");
        }
    }
}
