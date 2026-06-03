package com.fycs.smartrecruit.service;

import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.fycs.smartrecruit.common.ApiErrorCode;
import com.fycs.smartrecruit.common.BizException;
import com.fycs.smartrecruit.entity.BizApplication;
import com.fycs.smartrecruit.entity.CvResume;
import com.fycs.smartrecruit.entity.JobPost;
import com.fycs.smartrecruit.mapper.BizApplicationMapper;
import com.fycs.smartrecruit.mapper.CvResumeMapper;
import com.fycs.smartrecruit.mapper.JobPostMapper;
import com.fycs.smartrecruit.utils.AIResumeUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ApplicationCopilotService {

    @Autowired
    private BizApplicationMapper bizApplicationMapper;

    @Autowired
    private CvResumeMapper cvResumeMapper;

    @Autowired
    private JobPostMapper jobPostMapper;

    @Transactional(rollbackFor = Exception.class)
    public JSONObject generateCopilot(Long applicationId, String deepSeekApiKey, String deepSeekApiUrl) {
        BizApplication application = bizApplicationMapper.selectById(applicationId);
        if (application == null) {
            throw notFound("Application not found.");
        }

        CvResume resume = cvResumeMapper.selectById(application.getResumeId());
        JobPost jobPost = jobPostMapper.selectById(application.getJobPostId());
        if (resume == null || jobPost == null) {
            throw notFound("Resume or job post not found.");
        }

        String aiResult = AIResumeUtil.callDeepSeekToGenerateCopilot(
                resume.getAiParsedJson(),
                jobPost.getTitle(),
                jobPost.getDescription(),
                jobPost.getRequiredSkills(),
                deepSeekApiKey,
                deepSeekApiUrl
        );
        JSONObject copilotData = JSONUtil.parseObj(aiResult);

        application.setAiCopilotData(copilotData.toString());
        bizApplicationMapper.updateById(application);
        return copilotData;
    }

    private BizException notFound(String message) {
        return new BizException(ApiErrorCode.NOT_FOUND, message);
    }
}
