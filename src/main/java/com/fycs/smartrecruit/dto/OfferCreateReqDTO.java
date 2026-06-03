package com.fycs.smartrecruit.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class OfferCreateReqDTO {
    private Long applicationId;
    private String offerTitle;
    private String offerContent;
    private BigDecimal salaryMonthly;
    private String expectedOnboardDate;
    private String remark;
}
