package com.fycs.smartrecruit.dto;

import lombok.Data;

@Data
public class ApplicationMoveReqDTO {
    private Long applicationId;
    private String targetStatus;
    private String remark;
}
