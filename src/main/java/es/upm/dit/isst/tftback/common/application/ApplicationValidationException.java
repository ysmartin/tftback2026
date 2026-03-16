package es.upm.dit.isst.tftback.common.application;

public class ApplicationValidationException extends RuntimeException {

    public ApplicationValidationException(String message) {
        super(message);
    }
}
