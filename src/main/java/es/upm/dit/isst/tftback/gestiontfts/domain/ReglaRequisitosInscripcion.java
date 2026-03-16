package es.upm.dit.isst.tftback.gestiontfts.domain;

@FunctionalInterface
public interface ReglaRequisitosInscripcion {

    boolean validar(ExpedienteSnapshot expediente, MatriculaAnualSnapshot matricula, String planId);
}
