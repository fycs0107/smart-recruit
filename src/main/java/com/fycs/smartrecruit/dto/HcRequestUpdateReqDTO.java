package com.fycs.smartrecruit.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class HcRequestUpdateReqDTO {

    private Long deptId;
    private String jobTitle;
    private String levelName;
    private Integer headcount;
    private BigDecimal budgetMin;
    private BigDecimal budgetMax;
    private String urgency;
    private String reason;
    private Long managerApproverUserId;
    private Long hrbpApproverUserId;
    private String remark;
}
