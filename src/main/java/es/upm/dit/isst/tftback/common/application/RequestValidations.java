package es.upm.dit.isst.tftback.common.application;

public final class RequestValidations {

    private RequestValidations() {
    }

    public static String requireText(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new ApplicationValidationException(message);
        }
        return value;
    }

    public static <T> T requireNonNull(T value, String message) {
        if (value == null) {
            throw new ApplicationValidationException(message);
        }
        return value;
    }
}
