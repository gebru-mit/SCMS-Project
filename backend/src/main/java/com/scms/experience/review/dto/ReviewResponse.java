package com.scms.experience.review.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReviewResponse {

    private Long id;
    private Long courseId;
    private String courseCode;
    private String courseTitle;
    private Long studentId;
    private Integer rating;
    private String comment;
    private LocalDateTime createdAt;
}
