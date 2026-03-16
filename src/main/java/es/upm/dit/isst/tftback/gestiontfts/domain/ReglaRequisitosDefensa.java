package es.upm.dit.isst.tftback.gestiontfts.domain;

@FunctionalInterface
public interface ReglaRequisitosDefensa {

    boolean validar(ExpedienteSnapshot expediente, MatriculaAnualSnapshot matricula, String planId);
}
