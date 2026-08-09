package com.jackie.tenancyservice.exception;

public class LeaseConflictException extends RuntimeException {

    public LeaseConflictException(String message) {
        super(message);
    }
}
