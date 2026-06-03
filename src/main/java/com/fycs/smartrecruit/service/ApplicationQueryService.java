package com.fycs.smartrecruit.service;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fycs.smartrecruit.common.ApplicationStatus;
import com.fycs.smartrecruit.entity.BizApplication;
import com.fycs.smartrecruit.entity.CvResume;
import com.fycs.smartrecruit.entity.JobPost;
import com.fycs.smartrecruit.mapper.BizApplicationMapper;
import com.fycs.smartrecruit.mapper.CvResumeMapper;
import com.fycs.smartrecruit.mapper.JobPostMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;

@Service
public class ApplicationQueryService {

    @Autowired
    private BizApplicationMapper bizApplicationMapper;

    @Autowired
    private CvResumeMapper cvResumeMapper;

    @Autowired
    private JobPostMapper jobPostMapper;

    public JSONObject myList(Long currentUserId, String status, int pageNo, int pageSize) {
        LambdaQueryWrapper<BizApplication> countWrapper = buildMyListFilter(currentUserId, status);
        Long total = bizApplicationMapper.selectCount(countWrapper);

        JSONArray records = new JSONArray();
        if (total != null && total > 0) {
            int offset = (pageNo - 1) * pageSize;
            LambdaQueryWrapper<BizApplication> pageWrapper = buildMyListFilter(currentUserId, status);
            pageWrapper.orderByDesc(BizApplication::getUpdateTime)
                    .orderByDesc(BizApplication::getId)
                    .last("limit " + offset + "," + pageSize);
            List<BizApplication> rows = bizApplicationMapper.selectList(pageWrapper);
            records = toApplicationRecords(rows);
        }

        JSONObject page = new JSONObject();
        page.set("total", total == null ? 0 : total);
        page.set("pageNo", pageNo);
        page.set("pageSize", pageSize);
        page.set("records", records);
        return page;
    }

    public JSONObject kanban(Long jobPostId) {
        LambdaQueryWrapper<BizApplication> wrapper = new LambdaQueryWrapper<>();
        if (jobPostId != null) {
            wrapper.eq(BizApplication::getJobPostId, jobPostId);
        }
        wrapper.orderByDesc(BizApplication::getUpdateTime).orderByDesc(BizApplication::getId);
        List<BizApplication> applications = bizApplicationMapper.selectList(wrapper);

        JSONArray applied = new JSONArray();
        JSONArray screening = new JSONArray();
        JSONArray interview = new JSONArray();
        JSONArray offered = new JSONArray();
        JSONArray rejected = new JSONArray();

        JSONArray allRecords = toApplicationRecords(applications);
        for (Object recordObj : allRecords) {
            if (!(recordObj instanceof JSONObject record)) {
                continue;
            }
            String status = record.getStr("status");
            if (ApplicationStatus.APPLIED.equals(status)) {
                applied.add(record);
            } else if (ApplicationStatus.SCREENING.equals(status)) {
                screening.add(record);
            } else if (ApplicationStatus.INTERVIEW.equals(status)) {
                interview.add(record);
            } else if (ApplicationStatus.OFFERED.equals(status)) {
                offered.add(record);
            } else if (ApplicationStatus.REJECTED.equals(status)) {
                rejected.add(record);
            }
        }

        JSONObject board = new JSONObject();
        board.set(ApplicationStatus.APPLIED, applied);
        board.set(ApplicationStatus.SCREENING, screening);
        board.set(ApplicationStatus.INTERVIEW, interview);
        board.set(ApplicationStatus.OFFERED, offered);
        board.set(ApplicationStatus.REJECTED, rejected);
        return board;
    }

    private LambdaQueryWrapper<BizApplication> buildMyListFilter(Long currentUserId, String status) {
        LambdaQueryWrapper<BizApplication> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BizApplication::getUserId, currentUserId);
        if (StrUtil.isNotBlank(status)) {
            wrapper.eq(BizApplication::getStatus, status);
        }
        return wrapper;
    }

    private JSONArray toApplicationRecords(List<BizApplication> applications) {
        if (applications == null || applications.isEmpty()) {
            return new JSONArray();
        }

        Map<Long, CvResume> resumeMap = batchLoadResumes(applications);
        Map<Long, JobPost> jobPostMap = batchLoadJobPosts(applications);

        JSONArray records = new JSONArray();
        for (BizApplication application : applications) {
            records.add(toApplicationJson(application, resumeMap, jobPostMap));
        }
        return records;
    }

    private Map<Long, CvResume> batchLoadResumes(List<BizApplication> applications) {
        LinkedHashSet<Long> resumeIdSet = new LinkedHashSet<>();
        for (BizApplication application : applications) {
            if (application.getResumeId() != null) {
                resumeIdSet.add(application.getResumeId());
            }
        }
        List<Long> resumeIds = new ArrayList<>(resumeIdSet);

        if (resumeIds.isEmpty()) {
            return new HashMap<>();
        }
        List<CvResume> rows = cvResumeMapper.selectBatchIds(resumeIds);
        Map<Long, CvResume> resumeMap = new LinkedHashMap<>();
        for (CvResume row : rows) {
            resumeMap.put(row.getId(), row);
        }
        return resumeMap;
    }

    private Map<Long, JobPost> batchLoadJobPosts(List<BizApplication> applications) {
        LinkedHashSet<Long> jobPostIdSet = new LinkedHashSet<>();
        for (BizApplication application : applications) {
            if (application.getJobPostId() != null) {
                jobPostIdSet.add(application.getJobPostId());
            }
        }
        List<Long> jobPostIds = new ArrayList<>(jobPostIdSet);

        if (jobPostIds.isEmpty()) {
            return new HashMap<>();
        }
        List<JobPost> rows = jobPostMapper.selectBatchIds(jobPostIds);
        Map<Long, JobPost> jobPostMap = new LinkedHashMap<>();
        for (JobPost row : rows) {
            jobPostMap.put(row.getId(), row);
        }
        return jobPostMap;
    }

    private JSONObject toApplicationJson(BizApplication application, Map<Long, CvResume> resumeMap,
                                         Map<Long, JobPost> jobPostMap) {
        CvResume resume = resumeMap.get(application.getResumeId());
        JobPost jobPost = jobPostMap.get(application.getJobPostId());

        JSONObject item = new JSONObject();
        item.set("id", application.getId());
        item.set("userId", application.getUserId());
        item.set("resumeId", application.getResumeId());
        item.set("jobPostId", application.getJobPostId());
        item.set("jobTitle", jobPost == null ? "" : jobPost.getTitle());
        item.set("resumeCoreSkills", resume == null ? "" : resume.getCoreSkills());
        item.set("status", application.getStatus());
        item.set("aiCopilotData", parseCopilotOrNull(application.getAiCopilotData()));
        item.set("createTime", application.getCreateTime());
        item.set("updateTime", application.getUpdateTime());
        return item;
    }

    private JSONObject parseCopilotOrNull(String aiCopilotData) {
        if (StrUtil.isBlank(aiCopilotData)) {
            return null;
        }
        try {
            return JSONUtil.parseObj(aiCopilotData);
        } catch (Exception ignored) {
            return null;
        }
    }
}
