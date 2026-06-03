package com.fycs.smartrecruit.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("job_match_record")
public class JobMatchRecord {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;
    private Long resumeId;
    private Long jobPostId;
    private Integer score;
    private String evaluation;
    private String aiRawJson;
    private LocalDateTime createTime;
}
