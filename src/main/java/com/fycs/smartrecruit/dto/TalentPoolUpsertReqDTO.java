package com.fycs.smartrecruit.dto;

import lombok.Data;

@Data
public class TalentPoolUpsertReqDTO {
    private Long candidateUserId;
    private Long resumeId;
    private Long ownerUserId;
    private String source;
    private String poolStatus;
    private String tags;
    private String remark;
}
