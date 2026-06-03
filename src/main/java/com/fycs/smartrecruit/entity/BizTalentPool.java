package com.fycs.smartrecruit.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("biz_talent_pool")
public class BizTalentPool {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long candidateUserId;
    private Long resumeId;
    private Long ownerUserId;
    private String source;
    private String poolStatus;
    private String tags;
    private LocalDateTime lastContactTime;
    private Integer blacklistFlag;
    private String blacklistReason;
    private String remark;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
