package com.fycs.smartrecruit.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("biz_hc_request")
public class BizHcRequest {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String requestNo;
    private Long deptId;
    private Long requesterUserId;
    private String jobTitle;
    private String levelName;
    private Integer headcount;
    private BigDecimal budgetMin;
    private BigDecimal budgetMax;
    private String urgency;
    private String reason;
    private String status;
    private Long managerApproverUserId;
    private Long hrbpApproverUserId;
    private LocalDateTime managerApproveTime;
    private LocalDateTime hrbpApproveTime;
    private LocalDateTime submittedTime;
    private String rejectReason;
    private String remark;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
