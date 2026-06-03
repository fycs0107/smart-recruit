package com.fycs.smartrecruit.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("cv_resume")
public class CvResume {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;
    private String originalFileUrl;

    // MyBatis Plus 可以直接将这个 String 映射到 MySQL 8.0 的 JSON 字段
    private String aiParsedJson;

    private String coreSkills;
    private LocalDateTime updateTime;
}