package com.bruno.messagestatus.exceptions;

import com.bruno.messagestatus.domain.Status;

public class InvalidStatusTransitionException extends RuntimeException {

    private final Status from;
    private final Status to;

    public InvalidStatusTransitionException(Status from, Status to) {
        super("Cannot change status from %s to %s".formatted(from, to));
        this.from = from;
        this.to = to;
    }

    public Status getFrom() {
        return from;
    }

    public Status getTo() {
        return to;
    }
}
