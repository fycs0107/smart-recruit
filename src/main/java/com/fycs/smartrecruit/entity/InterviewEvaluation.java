package com.fycs.smartrecruit.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("interview_evaluation")
public class InterviewEvaluation {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long applicationId;
    private Long interviewerUserId;
    private Integer technicalScore;
    private Integer communicationScore;
    private Integer potentialScore;
    private String riskNotes;
    private String overallComment;
    private String aiSuggestionJson;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
