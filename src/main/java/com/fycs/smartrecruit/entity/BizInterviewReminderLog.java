package com.fycs.smartrecruit.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("biz_interview_reminder_log")
public class BizInterviewReminderLog {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long scheduleId;
    private String target;
    private String reminderType;
    private String sendStatus;
    private String payloadJson;
    private LocalDateTime createTime;
}
