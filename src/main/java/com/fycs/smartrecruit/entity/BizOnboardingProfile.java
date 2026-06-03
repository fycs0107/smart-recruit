package com.fycs.smartrecruit.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("biz_onboarding_profile")
public class BizOnboardingProfile {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long offerId;
    private Long candidateUserId;
    private String status;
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
    private LocalDateTime submitTime;
    private Long verifyUserId;
    private LocalDateTime verifyTime;
    private String rejectReason;
    private String remark;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
