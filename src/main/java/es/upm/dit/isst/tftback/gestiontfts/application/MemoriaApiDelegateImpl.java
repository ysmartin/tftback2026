package es.upm.dit.isst.tftback.gestiontfts.application;

import org.springframework.http.*;
import org.springframework.stereotype.*;
import org.springframework.transaction.annotation.*;

import es.upm.dit.isst.tftback.common.application.*;
import es.upm.dit.isst.tftback.generated.gestiontfts.api.*;
import es.upm.dit.isst.tftback.generated.gestiontfts.model.*;
import es.upm.dit.isst.tftback.gestiontfts.domain.*;

@Service
@Transactional
public class MemoriaApiDelegateImpl implements MemoriaApiDelegate {

    private final TftRepository tftRepository;
    private final TftApplicationSupport support;

    public MemoriaApiDelegateImpl(TftRepository tftRepository, TftApplicationSupport support) {
        this.tftRepository = tftRepository;
        this.support = support;
    }

    @Override
    public ResponseEntity<Void> depositarMemoria(
            String alumnoId,
            String planId,
            DepositarMemoriaRequest depositarMemoriaRequest) {
        Tft tft = support.requireTft(alumnoId, planId);
        Idioma idioma = depositarMemoriaRequest.getIdioma() == null
                ? tft.getIdiomaMemoria()
                : support.idioma(depositarMemoriaRequest.getIdioma());
        tft.depositarMemoria(depositarMemoriaRequest.getUriDocumento(), idioma);
        tftRepository.save(tft);
        return ResponseEntity.noContent().build();
    }

    @Override
    public ResponseEntity<Void> invalidarMemoria(
            String alumnoId,
            String planId,
            InvalidarMemoriaRequest invalidarMemoriaRequest) {
        Tft tft = support.requireTft(alumnoId, planId);
        tft.invalidarMemoria(invalidarMemoriaRequest.getMotivo());
        tftRepository.save(tft);
        return ResponseEntity.noContent().build();
    }
}
