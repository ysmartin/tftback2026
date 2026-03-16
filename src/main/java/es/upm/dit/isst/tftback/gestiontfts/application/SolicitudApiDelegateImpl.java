package es.upm.dit.isst.tftback.gestiontfts.application;

import org.springframework.http.*;
import org.springframework.stereotype.*;
import org.springframework.transaction.annotation.*;

import es.upm.dit.isst.tftback.generated.gestiontfts.api.*;
import es.upm.dit.isst.tftback.gestiontfts.domain.*;

@Service
@Transactional
public class SolicitudApiDelegateImpl implements SolicitudApiDelegate {

    private final TftRepository tftRepository;
    private final TftApplicationSupport support;

    public SolicitudApiDelegateImpl(TftRepository tftRepository, TftApplicationSupport support) {
        this.tftRepository = tftRepository;
        this.support = support;
    }

    @Override
    public ResponseEntity<Void> solicitarDefensa(String alumnoId, String planId) {
        Tft tft = support.requireTft(alumnoId, planId);
        tft.solicitarDefensa();
        tftRepository.save(tft);
        return ResponseEntity.noContent().build();
    }
}
