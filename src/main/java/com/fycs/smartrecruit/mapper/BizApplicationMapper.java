package com.fycs.smartrecruit.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.fycs.smartrecruit.entity.BizApplication;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface BizApplicationMapper extends BaseMapper<BizApplication> {

    @Select("SELECT status AS status, COUNT(*) AS cnt FROM biz_application GROUP BY status")
    List<Map<String, Object>> selectStatusCounts();
}
