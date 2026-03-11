package com.scms.workflow.assignment.dto;

import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SubmissionCreateRequest {

    @Size(max = 10000)
    private String contentText;

    @Size(max = 500)
    private String fileUrl;

    @Size(max = 500)
    private String submissionUrl;
}
