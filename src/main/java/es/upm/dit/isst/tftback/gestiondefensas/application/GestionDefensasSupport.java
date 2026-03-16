package es.upm.dit.isst.tftback.gestiondefensas.application;

import java.util.*;

import org.springframework.stereotype.*;

import es.upm.dit.isst.tftback.common.application.*;
import es.upm.dit.isst.tftback.gestiondefensas.domain.*;

@Component
public class GestionDefensasSupport {

    private final ConvocatoriaRepository convocatoriaRepository;
    private final SesionDefensaRepository sesionDefensaRepository;

    public GestionDefensasSupport(
            ConvocatoriaRepository convocatoriaRepository,
            SesionDefensaRepository sesionDefensaRepository) {
        this.convocatoriaRepository = convocatoriaRepository;
        this.sesionDefensaRepository = sesionDefensaRepository;
    }

    public Convocatoria requireConvocatoria(Long convocatoriaId) {
        return convocatoriaRepository.findById(convocatoriaId)
                .orElseThrow(() -> new ResourceNotFoundException("No existe la convocatoria indicada."));
    }

    public SesionDefensa requireSesion(Long convocatoriaId, Long sesionId) {
        return sesionDefensaRepository.findBySesionIdAndConvocatoriaConvocatoriaId(sesionId, convocatoriaId)
                .orElseThrow(() -> new ResourceNotFoundException("No existe la sesion de defensa indicada."));
    }

    public Defensa requireDefensa(SesionDefensa sesionDefensa, Long defensaId) {
        return sesionDefensa.getDefensas().stream()
                .filter(defensa -> Objects.equals(defensa.getDefensaId(), defensaId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("No existe la defensa indicada en la sesion."));
    }

    public Defensa requireDefensa(SesionDefensa sesionDefensa, TftRef tftRef) {
        return sesionDefensa.getDefensas().stream()
                .filter(defensa -> Objects.equals(defensa.getTftRef(), tftRef))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("No existe la defensa indicada en la sesion."));
    }

    public Acta requireActa(Defensa defensa) {
        if (defensa.getActa() == null) {
            throw new ResourceNotFoundException("La defensa indicada no tiene acta.");
        }
        return defensa.getActa();
    }

    public int totalDefensas(Long convocatoriaId) {
        return sesionDefensaRepository.findByConvocatoriaConvocatoriaId(convocatoriaId).stream()
                .mapToInt(sesion -> sesion.getDefensas().size())
                .sum();
    }

    public int mhConcedidas(Long convocatoriaId) {
        return (int) sesionDefensaRepository.findByConvocatoriaConvocatoriaId(convocatoriaId).stream()
                .flatMap(sesion -> sesion.getDefensas().stream())
                .filter(defensa -> defensa.getEstado() == EstadoDefensa.DEFINITIVA)
                .filter(defensa -> defensa.getActa() != null && defensa.getActa().getPropuestaMH() != null)
                .count();
    }
}
