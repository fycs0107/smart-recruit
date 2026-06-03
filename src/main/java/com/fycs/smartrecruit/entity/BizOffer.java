package com.fycs.smartrecruit.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("biz_offer")
public class BizOffer {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long applicationId;
    private Long candidateUserId;
    private Long jobPostId;
    private Long hrUserId;
    private String status;
    private String offerTitle;
    private String offerContent;
    private BigDecimal salaryMonthly;
    private LocalDate expectedOnboardDate;
    private Long approveUserId;
    private LocalDateTime approveTime;
    private LocalDateTime issueTime;
    private LocalDateTime candidateConfirmTime;
    private String candidateRemark;
    private String remark;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
