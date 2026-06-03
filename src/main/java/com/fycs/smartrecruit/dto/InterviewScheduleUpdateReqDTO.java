package com.fycs.smartrecruit.dto;

import lombok.Data;

@Data
public class InterviewScheduleUpdateReqDTO {

    private Long interviewerUserId;
    private String scheduledTime;
    private Integer durationMinutes;
    private String meetingType;
    private String meetingLink;
    private String meetingAddress;
    private String remark;
}
