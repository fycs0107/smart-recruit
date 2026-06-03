package com.fycs.smartrecruit.service;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fycs.smartrecruit.common.JobPostStatus;
import com.fycs.smartrecruit.entity.CvResume;
import com.fycs.smartrecruit.entity.JobMatchRecord;
import com.fycs.smartrecruit.entity.JobPost;
import com.fycs.smartrecruit.mapper.CvResumeMapper;
import com.fycs.smartrecruit.mapper.JobMatchRecordMapper;
import com.fycs.smartrecruit.mapper.JobPostMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;

@Service
public class JobQueryService {

    @Autowired
    private JobPostMapper jobPostMapper;

    @Autowired
    private JobMatchRecordMapper jobMatchRecordMapper;

    @Autowired
    private CvResumeMapper cvResumeMapper;

    public JSONObject list(String keyword, String status, Integer urgentOnly, int pageNo, int pageSize, int offset) {
        LambdaQueryWrapper<JobPost> countWrapper = buildJobListFilter(keyword, status, urgentOnly);
        Long total = jobPostMapper.selectCount(countWrapper);

        List<JobPost> records = List.of();
        if (total != null && total > 0) {
            LambdaQueryWrapper<JobPost> pageWrapper = buildJobListFilter(keyword, status, urgentOnly);
            pageWrapper.orderByDesc(JobPost::getUrgentFlag)
                    .orderByDesc(JobPost::getCreateTime)
                    .orderByDesc(JobPost::getId)
                    .last("limit " + offset + "," + pageSize);
            records = jobPostMapper.selectList(pageWrapper);
        }

        JSONObject pageData = new JSONObject();
        pageData.set("total", total == null ? 0 : total);
        pageData.set("pageNo", pageNo);
        pageData.set("pageSize", pageSize);
        pageData.set("records", records);
        return pageData;
    }

    public JSONArray matchTop(Long jobPostId, int limit) {
        LambdaQueryWrapper<JobMatchRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(JobMatchRecord::getJobPostId, jobPostId)
                .orderByDesc(JobMatchRecord::getScore)
                .orderByDesc(JobMatchRecord::getId)
                .last("limit " + limit);

        List<JobMatchRecord> rows = jobMatchRecordMapper.selectList(wrapper);
        Map<Long, CvResume> resumeMap = batchLoadResumes(rows);

        JSONArray result = new JSONArray();
        for (JobMatchRecord row : rows) {
            CvResume resume = resumeMap.get(row.getResumeId());
            JSONObject item = new JSONObject();
            item.set("recordId", row.getId());
            item.set("resumeId", row.getResumeId());
            item.set("jobPostId", row.getJobPostId());
            item.set("score", row.getScore());
            item.set("evaluation", row.getEvaluation());
            item.set("createTime", row.getCreateTime());
            item.set("resumeCoreSkills", resume == null ? "" : resume.getCoreSkills());
            result.add(item);
        }
        return result;
    }

    private LambdaQueryWrapper<JobPost> buildJobListFilter(String keyword, String status, Integer urgentOnly) {
        LambdaQueryWrapper<JobPost> wrapper = new LambdaQueryWrapper<>();
        if (JobPostStatus.isValid(status)) {
            wrapper.eq(JobPost::getStatus, status);
        }
        if (urgentOnly != null && urgentOnly == 1) {
            wrapper.eq(JobPost::getUrgentFlag, 1);
        }
        if (StrUtil.isNotBlank(keyword)) {
            wrapper.and(w -> w.like(JobPost::getTitle, keyword).or().like(JobPost::getDescription, keyword));
        }
        return wrapper;
    }

    private Map<Long, CvResume> batchLoadResumes(List<JobMatchRecord> rows) {
        LinkedHashSet<Long> resumeIdSet = new LinkedHashSet<>();
        for (JobMatchRecord row : rows) {
            if (row.getResumeId() != null) {
                resumeIdSet.add(row.getResumeId());
            }
        }
        List<Long> resumeIds = new ArrayList<>(resumeIdSet);
        if (resumeIds.isEmpty()) {
            return new LinkedHashMap<>();
        }
        List<CvResume> resumes = cvResumeMapper.selectBatchIds(resumeIds);
        Map<Long, CvResume> resumeMap = new LinkedHashMap<>();
        for (CvResume resume : resumes) {
            resumeMap.put(resume.getId(), resume);
        }
        return resumeMap;
    }
}
