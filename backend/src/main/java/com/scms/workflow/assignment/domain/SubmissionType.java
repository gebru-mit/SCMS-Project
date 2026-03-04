package com.scms.workflow.assignment.domain;

/**
 * Assignment submission type; values match DB constraint chk_assignments_submission_type.
 */
public enum SubmissionType {
    TEXT,
    FILE,
    URL,
    NONE
}
