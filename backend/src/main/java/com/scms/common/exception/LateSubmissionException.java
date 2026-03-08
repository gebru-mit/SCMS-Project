package com.scms.common.exception;

/**
 * Thrown when a student attempts to submit an assignment after the deadline.
 */
public class LateSubmissionException extends RuntimeException {

    public LateSubmissionException(String message) {
        super(message);
    }
}
