package com.scms.common.exception;

/**
 * Thrown when an instructor attempts to delete an assignment that has submissions.
 */
public class AssignmentHasSubmissionsException extends RuntimeException {

    public AssignmentHasSubmissionsException(String message) {
        super(message);
    }
}
