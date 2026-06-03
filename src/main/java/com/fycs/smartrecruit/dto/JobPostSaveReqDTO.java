package com.fycs.smartrecruit.dto;

import lombok.Data;

@Data
public class JobPostSaveReqDTO {
    private String title;
    private String description;
    private String requiredSkills;
    private String status;
    private Integer urgentFlag;
}
