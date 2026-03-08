package com.scms.common.exception;

/**
 * Thrown when an attempt is made to edit a grade that has been finally approved.
 */
public class GradeLockedException extends RuntimeException {

    public GradeLockedException(String message) {
        super(message);
    }
}
