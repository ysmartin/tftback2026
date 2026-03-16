package es.upm.dit.isst.tftback.common.domain;

public class InvalidStateTransition extends DomainRuleViolation {

    public InvalidStateTransition(String message) {
        super(message);
    }
}
