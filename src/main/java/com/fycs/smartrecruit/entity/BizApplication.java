package com.fycs.smartrecruit.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("biz_application")
public class BizApplication {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;
    private Long resumeId;
    private Long jobId;
    private Long jobPostId;
    private Integer currentStage;
    private String status;
    private String aiCopilotData;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
