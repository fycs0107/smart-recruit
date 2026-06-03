package com.fycs.smartrecruit.dto;

import lombok.Data;

@Data
public class DepartmentSaveReqDTO {
    private Long parentId;
    private String name;
    private Long managerUserId;
    private Integer sortNo;
}
