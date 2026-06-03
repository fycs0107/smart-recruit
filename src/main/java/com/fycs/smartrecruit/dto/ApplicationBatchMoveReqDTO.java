package com.fycs.smartrecruit.dto;

import lombok.Data;

import java.util.List;

@Data
public class ApplicationBatchMoveReqDTO {
    private List<Long> applicationIds;
    private String targetStatus;
    private String remark;
}
