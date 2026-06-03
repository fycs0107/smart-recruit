package com.fycs.smartrecruit.service;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fycs.smartrecruit.common.ApiErrorCode;
import com.fycs.smartrecruit.common.BizException;
import com.fycs.smartrecruit.entity.CvResume;
import com.fycs.smartrecruit.entity.JobMatchRecord;
import com.fycs.smartrecruit.entity.JobPost;
import com.fycs.smartrecruit.mapper.CvResumeMapper;
import com.fycs.smartrecruit.mapper.JobMatchRecordMapper;
import com.fycs.smartrecruit.mapper.JobPostMapper;
import com.fycs.smartrecruit.utils.AIResumeUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ResumeMatchService {

    @Autowired
    private CvResumeMapper cvResumeMapper;

    @Autowired
    private JobPostMapper jobPostMapper;

    @Autowired
    private JobMatchRecordMapper jobMatchRecordMapper;

    @Transactional(rollbackFor = Exception.class)
    public JSONObject matchScore(Long resumeId, Long jobPostId, Long currentUserId, String deepSeekApiKey,
                                 String deepSeekApiUrl) {
        CvResume resume = requireOwnedResume(resumeId, currentUserId);
        JobPost jobPost = jobPostMapper.selectById(jobPostId);
        if (jobPost == null) {
            throw notFound("Job post not found.");
        }

        String aiResult = AIResumeUtil.callDeepSeekToMatchScore(
                resume.getAiParsedJson(),
                jobPost.getTitle(),
                jobPost.getDescription(),
                jobPost.getRequiredSkills(),
                deepSeekApiKey,
                deepSeekApiUrl
        );

        JSONObject resultObj = JSONUtil.parseObj(aiResult);
        int score = normalizeScore(resultObj.getInt("score"));
        String evaluation = StrUtil.blankToDefault(StrUtil.trim(resultObj.getStr("evaluation")),
                "Insufficient data for confident match.");
        if (evaluation.length() > 100) {
            evaluation = evaluation.substring(0, 100);
        }

        JobMatchRecord record = new JobMatchRecord();
        record.setUserId(currentUserId);
        record.setResumeId(resumeId);
        record.setJobPostId(jobPostId);
        record.setScore(score);
        record.setEvaluation(evaluation);
        record.setAiRawJson(aiResult);
        jobMatchRecordMapper.insert(record);

        JSONObject response = new JSONObject();
        response.set("recordId", record.getId());
        response.set("score", score);
        response.set("evaluation", evaluation);
        return response;
    }

    public JSONArray matchHistory(Long resumeId, Long currentUserId) {
        requireOwnedResume(resumeId, currentUserId);

        LambdaQueryWrapper<JobMatchRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(JobMatchRecord::getResumeId, resumeId)
                .eq(JobMatchRecord::getUserId, currentUserId)
                .orderByDesc(JobMatchRecord::getCreateTime)
                .orderByDesc(JobMatchRecord::getId);

        List<JobMatchRecord> rows = jobMatchRecordMapper.selectList(wrapper);
        JSONArray list = new JSONArray();
        for (JobMatchRecord row : rows) {
            JobPost jobPost = jobPostMapper.selectById(row.getJobPostId());
            JSONObject item = new JSONObject();
            item.set("recordId", row.getId());
            item.set("jobPostId", row.getJobPostId());
            item.set("jobTitle", jobPost == null ? "" : jobPost.getTitle());
            item.set("score", row.getScore());
            item.set("evaluation", row.getEvaluation());
            item.set("createTime", row.getCreateTime());
            list.add(item);
        }
        return list;
    }

    private CvResume requireOwnedResume(Long resumeId, Long currentUserId) {
        CvResume resume = cvResumeMapper.selectById(resumeId);
        if (resume == null) {
            throw notFound("Resume not found.");
        }
        if (!currentUserId.equals(resume.getUserId())) {
            throw forbidden("No permission to access this resume.");
        }
        return resume;
    }

    private int normalizeScore(Integer score) {
        if (score == null) {
            return 0;
        }
        if (score < 0) {
            return 0;
        }
        if (score > 100) {
            return 100;
        }
        return score;
    }

    private BizException notFound(String message) {
        return new BizException(ApiErrorCode.NOT_FOUND, message);
    }

    private BizException forbidden(String message) {
        return new BizException(ApiErrorCode.FORBIDDEN, message);
    }
}
