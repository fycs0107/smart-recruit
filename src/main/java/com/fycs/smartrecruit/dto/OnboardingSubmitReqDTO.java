package com.fycs.smartrecruit.dto;

import lombok.Data;

@Data
public class OnboardingSubmitReqDTO {

    private String realName;
    private String phone;
    private String email;
    private String idCardNo;
    private String bankAccountName;
    private String bankAccountNo;
    private String bankName;
    private String emergencyContactName;
    private String emergencyContactPhone;
    private String educationProofUrl;
    private String identityCardFrontUrl;
    private String identityCardBackUrl;
    private String address;
    private String remark;
}
