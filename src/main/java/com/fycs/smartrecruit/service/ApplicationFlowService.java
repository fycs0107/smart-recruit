package com.fycs.smartrecruit.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fycs.smartrecruit.common.ApiErrorCode;
import com.fycs.smartrecruit.common.ApplicationStatus;
import com.fycs.smartrecruit.common.BizException;
import com.fycs.smartrecruit.common.JobPostStatus;
import com.fycs.smartrecruit.entity.BizApplication;
import com.fycs.smartrecruit.entity.BizApplicationLog;
import com.fycs.smartrecruit.entity.CvResume;
import com.fycs.smartrecruit.entity.JobPost;
import com.fycs.smartrecruit.mapper.BizApplicationLogMapper;
import com.fycs.smartrecruit.mapper.BizApplicationMapper;
import com.fycs.smartrecruit.mapper.CvResumeMapper;
import com.fycs.smartrecruit.mapper.JobPostMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class ApplicationFlowService {

    @Autowired
    private BizApplicationMapper bizApplicationMapper;

    @Autowired
    private BizApplicationLogMapper bizApplicationLogMapper;

    @Autowired
    private CvResumeMapper cvResumeMapper;

    @Autowired
    private JobPostMapper jobPostMapper;

    @Transactional(rollbackFor = Exception.class)
    public BizApplication submitApplication(Long currentUserId, Long resumeId, Long jobPostId, String remark) {
        CvResume resume = cvResumeMapper.selectById(resumeId);
        if (resume == null) {
            throw notFound("Resume not found.");
        }
        if (!currentUserId.equals(resume.getUserId())) {
            throw forbidden("No permission to use this resume.");
        }
        JobPost jobPost = jobPostMapper.selectById(jobPostId);
        if (jobPost == null) {
            throw notFound("Job post not found.");
        }
        if (!JobPostStatus.isOpen(jobPost.getStatus())) {
            throw conflict("Job post is not open for application.");
        }
        if (findApplication(currentUserId, jobPostId) != null) {
            throw conflict("Application already exists.");
        }

        BizApplication application = new BizApplication();
        application.setUserId(currentUserId);
        application.setResumeId(resumeId);
        application.setJobId(jobPostId);
        application.setJobPostId(jobPostId);
        application.setCurrentStage(statusToLegacyStage(ApplicationStatus.APPLIED));
        application.setStatus(ApplicationStatus.APPLIED);
        bizApplicationMapper.insert(application);

        insertLog(application.getId(), null, ApplicationStatus.APPLIED, currentUserId, remark);
        return application;
    }

    @Transactional(rollbackFor = Exception.class)
    public BizApplication moveApplication(Long applicationId, String targetStatus, Long operatorUserId, String remark) {
        if (!ApplicationStatus.isValid(targetStatus)) {
            throw badRequest("Invalid application status.");
        }

        BizApplication application = bizApplicationMapper.selectById(applicationId);
        if (application == null) {
            throw notFound("Application not found.");
        }

        String fromStatus = application.getStatus();
        if (!ApplicationStatus.canMove(fromStatus, targetStatus)) {
            throw conflict("Invalid status transition: " + fromStatus + " -> " + targetStatus);
        }
        application.setStatus(targetStatus);
        application.setCurrentStage(statusToLegacyStage(targetStatus));
        bizApplicationMapper.updateById(application);
        insertLog(application.getId(), fromStatus, targetStatus, operatorUserId, remark);
        return application;
    }

    @Transactional(rollbackFor = Exception.class)
    public List<BizApplication> batchMoveApplications(List<Long> applicationIds, String targetStatus, Long operatorUserId,
                                                      String remark) {
        if (applicationIds == null || applicationIds.isEmpty()) {
            throw badRequest("applicationIds cannot be empty.");
        }
        if (!ApplicationStatus.isValid(targetStatus)) {
            throw badRequest("Invalid application status.");
        }

        List<BizApplication> moved = new ArrayList<>();
        for (Long applicationId : applicationIds) {
            if (applicationId == null) {
                continue;
            }
            BizApplication one = moveApplication(applicationId, targetStatus, operatorUserId, remark);
            moved.add(one);
        }
        return moved;
    }

    public CvResume resolveLatestResume(Long currentUserId) {
        LambdaQueryWrapper<CvResume> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CvResume::getUserId, currentUserId)
                .orderByDesc(CvResume::getUpdateTime)
                .orderByDesc(CvResume::getId)
                .last("limit 1");
        return cvResumeMapper.selectOne(wrapper);
    }

    public BizApplication findApplication(Long currentUserId, Long jobPostId) {
        LambdaQueryWrapper<BizApplication> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BizApplication::getUserId, currentUserId)
                .eq(BizApplication::getJobPostId, jobPostId)
                .last("limit 1");
        return bizApplicationMapper.selectOne(wrapper);
    }

    private void insertLog(Long applicationId, String fromStatus, String toStatus, Long operatorUserId, String remark) {
        BizApplicationLog log = new BizApplicationLog();
        log.setApplicationId(applicationId);
        log.setFromStatus(fromStatus);
        log.setToStatus(toStatus);
        log.setOperatorUserId(operatorUserId);
        log.setRemark(remark == null ? "" : remark);
        bizApplicationLogMapper.insert(log);
    }

    private Integer statusToLegacyStage(String status) {
        if (ApplicationStatus.SCREENING.equals(status)) {
            return 2;
        }
        if (ApplicationStatus.INTERVIEW.equals(status)) {
            return 3;
        }
        if (ApplicationStatus.OFFERED.equals(status)) {
            return 5;
        }
        if (ApplicationStatus.REJECTED.equals(status)) {
            return -1;
        }
        return 1;
    }

    private BizException badRequest(String message) {
        return new BizException(ApiErrorCode.BAD_REQUEST, message);
    }

    private BizException forbidden(String message) {
        return new BizException(ApiErrorCode.FORBIDDEN, message);
    }

    private BizException notFound(String message) {
        return new BizException(ApiErrorCode.NOT_FOUND, message);
    }

    private BizException conflict(String message) {
        return new BizException(ApiErrorCode.CONFLICT, message);
    }
}
