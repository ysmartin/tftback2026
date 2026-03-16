package es.upm.dit.isst.tftback.common.application;

public class BadRequestException extends RuntimeException {

    public BadRequestException(String message) {
        super(message);
    }
}
