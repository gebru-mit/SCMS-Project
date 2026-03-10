package com.scms.common.exception;

public class CourseNotCompletedException extends RuntimeException {

    public CourseNotCompletedException(String message) {
        super(message);
    }
}
