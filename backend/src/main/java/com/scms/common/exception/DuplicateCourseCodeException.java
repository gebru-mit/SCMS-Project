package com.scms.common.exception;

public class DuplicateCourseCodeException extends RuntimeException {

    public DuplicateCourseCodeException(String message) {
        super(message);
    }
}
