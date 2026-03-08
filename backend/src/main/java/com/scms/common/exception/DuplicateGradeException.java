package com.scms.common.exception;

/**
 * Thrown when a grade already exists for the same enrollment and assignment.
 */
public class DuplicateGradeException extends RuntimeException {

    public DuplicateGradeException(String message) {
        super(message);
    }
}
