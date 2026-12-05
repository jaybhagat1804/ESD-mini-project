package com.academicerp.placement.exception;

/** Request conflicts with existing data -> 409. */
public class DuplicateResourceException extends RuntimeException {

    public DuplicateResourceException(String message) {
        super(message);
    }
}
