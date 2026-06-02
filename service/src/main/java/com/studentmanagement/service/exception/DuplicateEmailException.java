package com.studentmanagement.service.exception;

/**
 * Thrown when a student email already exists in the system.
 */
public class DuplicateEmailException extends RuntimeException {

    public DuplicateEmailException(String email) {
        super("A student with email '" + email + "' already exists");
    }
}
