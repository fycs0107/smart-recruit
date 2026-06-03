package com.fycs.smartrecruit.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("biz_application_log")
public class BizApplicationLog {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long applicationId;
    private String fromStatus;
    private String toStatus;
    private Long operatorUserId;
    private String remark;
    private LocalDateTime createTime;
}
