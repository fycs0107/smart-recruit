package com.fycs.smartrecruit.dto;

import lombok.Data;

@Data
public class SysDictSaveReqDTO {
    private String dictType;
    private String dictCode;
    private String dictLabel;
    private Integer sortNo;
    private Integer enabled;
    private String remark;
}
