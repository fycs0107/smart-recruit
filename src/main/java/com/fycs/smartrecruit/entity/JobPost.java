package com.fycs.smartrecruit.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("job_post")
public class JobPost {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String title;
    private String description;
    private String requiredSkills;
    private String status;
    private Integer urgentFlag;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
