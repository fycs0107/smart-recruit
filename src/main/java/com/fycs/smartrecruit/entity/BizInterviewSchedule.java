package com.fycs.smartrecruit.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("biz_interview_schedule")
public class BizInterviewSchedule {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long applicationId;
    private Long candidateUserId;
    private Long interviewerUserId;
    private Long schedulerUserId;
    private LocalDateTime scheduledTime;
    private Integer durationMinutes;
    private String meetingType;
    private String meetingLink;
    private String meetingAddress;
    private String status;
    private String candidateConfirmStatus;
    private String interviewerConfirmStatus;
    private String candidateNotifyStatus;
    private String interviewerNotifyStatus;
    private LocalDateTime candidateNotifyTime;
    private LocalDateTime interviewerNotifyTime;
    private LocalDateTime candidateConfirmTime;
    private LocalDateTime interviewerConfirmTime;
    private String cancelReason;
    private String remark;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
