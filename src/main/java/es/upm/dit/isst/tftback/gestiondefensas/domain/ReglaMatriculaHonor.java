package es.upm.dit.isst.tftback.gestiondefensas.domain;

public interface ReglaMatriculaHonor {

    int maxMHPermitidas(int totalDefensas);

    default boolean puedeConcederMh(int totalDefensas, int mhConcedidas) {
        return mhConcedidas < maxMHPermitidas(totalDefensas);
    }
}
