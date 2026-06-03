package com.fycs.smartrecruit.dto;

import lombok.Data;

@Data
public class InterviewEvaluateReqDTO {
    private Long applicationId;
    private Integer technicalScore;
    private Integer communicationScore;
    private Integer potentialScore;
    private String riskNotes;
    private String overallComment;
}
