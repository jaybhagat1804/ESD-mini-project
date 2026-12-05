package com.academicerp.placement.exception;

/** Request is well-formed but violates a business rule -> 400. */
public class InvalidRequestException extends RuntimeException {

    public InvalidRequestException(String message) {
        super(message);
    }
}
