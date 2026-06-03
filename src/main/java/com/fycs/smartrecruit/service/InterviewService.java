package com.fycs.smartrecruit.service;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fycs.smartrecruit.common.ApiErrorCode;
import com.fycs.smartrecruit.common.BizException;
import com.fycs.smartrecruit.dto.InterviewEvaluateReqDTO;
import com.fycs.smartrecruit.entity.BizApplication;
import com.fycs.smartrecruit.entity.CvResume;
import com.fycs.smartrecruit.entity.InterviewEvaluation;
import com.fycs.smartrecruit.entity.JobPost;
import com.fycs.smartrecruit.mapper.BizApplicationMapper;
import com.fycs.smartrecruit.mapper.CvResumeMapper;
import com.fycs.smartrecruit.mapper.InterviewEvaluationMapper;
import com.fycs.smartrecruit.mapper.JobPostMapper;
import com.fycs.smartrecruit.utils.AIResumeUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class InterviewService {

    @Autowired
    private InterviewEvaluationMapper interviewEvaluationMapper;

    @Autowired
    private BizApplicationMapper bizApplicationMapper;

    @Autowired
    private CvResumeMapper cvResumeMapper;

    @Autowired
    private JobPostMapper jobPostMapper;

    @Transactional(rollbackFor = Exception.class)
    public InterviewEvaluation evaluate(InterviewEvaluateReqDTO req, Long currentUserId, String deepSeekApiKey,
                                        String deepSeekApiUrl) {
        if (req == null || req.getApplicationId() == null) {
            throw badRequest("applicationId is required.");
        }
        validateScore(req.getTechnicalScore(), "technicalScore");
        validateScore(req.getCommunicationScore(), "communicationScore");
        validateScore(req.getPotentialScore(), "potentialScore");

        BizApplication application = bizApplicationMapper.selectById(req.getApplicationId());
        if (application == null) {
            throw notFound("Application not found.");
        }
        CvResume resume = cvResumeMapper.selectById(application.getResumeId());
        JobPost jobPost = jobPostMapper.selectById(application.getJobPostId());
        if (resume == null || jobPost == null) {
            throw notFound("Resume or job post not found.");
        }

        String aiSuggestion = AIResumeUtil.callDeepSeekToGenerateInterviewSuggestion(
                resume.getAiParsedJson(),
                jobPost.getTitle(),
                req.getTechnicalScore(),
                req.getCommunicationScore(),
                req.getPotentialScore(),
                req.getRiskNotes(),
                req.getOverallComment(),
                deepSeekApiKey,
                deepSeekApiUrl
        );

        InterviewEvaluation evaluation = new InterviewEvaluation();
        evaluation.setApplicationId(req.getApplicationId());
        evaluation.setInterviewerUserId(currentUserId);
        evaluation.setTechnicalScore(req.getTechnicalScore());
        evaluation.setCommunicationScore(req.getCommunicationScore());
        evaluation.setPotentialScore(req.getPotentialScore());
        evaluation.setRiskNotes(StrUtil.blankToDefault(req.getRiskNotes(), ""));
        evaluation.setOverallComment(StrUtil.blankToDefault(req.getOverallComment(), ""));
        evaluation.setAiSuggestionJson(JSONUtil.parseObj(aiSuggestion).toString());
        interviewEvaluationMapper.insert(evaluation);
        return evaluation;
    }

    public JSONObject detail(Long applicationId) {
        BizApplication application = bizApplicationMapper.selectById(applicationId);
        if (application == null) {
            throw notFound("Application not found.");
        }

        LambdaQueryWrapper<InterviewEvaluation> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(InterviewEvaluation::getApplicationId, applicationId)
                .orderByDesc(InterviewEvaluation::getId)
                .last("limit 1");
        InterviewEvaluation latest = interviewEvaluationMapper.selectOne(wrapper);

        JSONObject data = buildDetail(application);
        data.set("latestEvaluation", latest == null ? null : toEvaluationJson(latest));
        return data;
    }

    public JSONArray list(Long applicationId) {
        if (bizApplicationMapper.selectById(applicationId) == null) {
            throw notFound("Application not found.");
        }

        LambdaQueryWrapper<InterviewEvaluation> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(InterviewEvaluation::getApplicationId, applicationId)
                .orderByDesc(InterviewEvaluation::getId);

        List<InterviewEvaluation> rows = interviewEvaluationMapper.selectList(wrapper);
        JSONArray result = new JSONArray();
        for (InterviewEvaluation evaluation : rows) {
            result.add(toEvaluationJson(evaluation));
        }
        return result;
    }

    private JSONObject buildDetail(BizApplication application) {
        CvResume resume = cvResumeMapper.selectById(application.getResumeId());
        JobPost jobPost = jobPostMapper.selectById(application.getJobPostId());

        JSONObject data = new JSONObject();
        data.set("applicationId", application.getId());
        data.set("status", application.getStatus());
        data.set("resumeId", application.getResumeId());
        data.set("resumeCoreSkills", resume == null ? "" : resume.getCoreSkills());
        data.set("jobPostId", application.getJobPostId());
        data.set("jobTitle", jobPost == null ? "" : jobPost.getTitle());
        data.set("aiCopilotData", StrUtil.isBlank(application.getAiCopilotData())
                ? null : JSONUtil.parseObj(application.getAiCopilotData()));
        return data;
    }

    private JSONObject toEvaluationJson(InterviewEvaluation evaluation) {
        JSONObject item = new JSONObject();
        item.set("id", evaluation.getId());
        item.set("applicationId", evaluation.getApplicationId());
        item.set("interviewerUserId", evaluation.getInterviewerUserId());
        item.set("technicalScore", evaluation.getTechnicalScore());
        item.set("communicationScore", evaluation.getCommunicationScore());
        item.set("potentialScore", evaluation.getPotentialScore());
        item.set("riskNotes", evaluation.getRiskNotes());
        item.set("overallComment", evaluation.getOverallComment());
        item.set("aiSuggestionJson", StrUtil.isBlank(evaluation.getAiSuggestionJson())
                ? null : JSONUtil.parseObj(evaluation.getAiSuggestionJson()));
        item.set("createTime", evaluation.getCreateTime());
        return item;
    }

    private void validateScore(Integer score, String fieldName) {
        if (score == null || score < 0 || score > 100) {
            throw badRequest(fieldName + " must be an integer between 0 and 100.");
        }
    }

    private BizException badRequest(String message) {
        return new BizException(ApiErrorCode.BAD_REQUEST, message);
    }

    private BizException notFound(String message) {
        return new BizException(ApiErrorCode.NOT_FOUND, message);
    }
}
