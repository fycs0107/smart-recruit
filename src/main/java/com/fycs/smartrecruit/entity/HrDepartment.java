package com.fycs.smartrecruit.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("hr_department")
public class HrDepartment {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long parentId;
    private String deptName;
    private String name;
    private Long leaderId;
    private Long managerUserId;
    private Integer sortNo;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
