package com.fycs.smartrecruit.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.fycs.smartrecruit.entity.JobPost;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface JobPostMapper extends BaseMapper<JobPost> {
}
