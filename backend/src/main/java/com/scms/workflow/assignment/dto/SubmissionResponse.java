package com.scms.workflow.assignment.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SubmissionResponse {

    private Long id;
    private Long enrollmentId;
    private Long assignmentId;
    private Long courseId;
    private String courseTitle;
    private String assignmentTitle;
    private Long studentId;
    private String contentText;
    private String fileUrl;
    private String submissionUrl;
    private LocalDateTime submittedAt;
}
