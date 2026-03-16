package es.upm.dit.isst.tftback.gestiondefensas.domain;

import java.util.*;

import org.springframework.data.jpa.repository.JpaRepository;

public interface SesionDefensaRepository extends JpaRepository<SesionDefensa, Long> {

    List<SesionDefensa> findByConvocatoriaConvocatoriaId(Long convocatoriaId);

    Optional<SesionDefensa> findBySesionIdAndConvocatoriaConvocatoriaId(Long sesionId, Long convocatoriaId);
}
