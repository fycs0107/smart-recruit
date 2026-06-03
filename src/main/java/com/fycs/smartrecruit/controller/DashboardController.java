package com.fycs.smartrecruit.controller;

import cn.hutool.json.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fycs.smartrecruit.common.ApplicationStatus;
import com.fycs.smartrecruit.common.PageRequestUtil;
import com.fycs.smartrecruit.common.PermissionGuard;
import com.fycs.smartrecruit.common.ResultDTO;
import com.fycs.smartrecruit.entity.BizApplication;
import com.fycs.smartrecruit.entity.JobMatchRecord;
import com.fycs.smartrecruit.mapper.BizApplicationMapper;
import com.fycs.smartrecruit.mapper.CvResumeMapper;
import com.fycs.smartrecruit.mapper.InterviewEvaluationMapper;
import com.fycs.smartrecruit.mapper.JobMatchRecordMapper;
import com.fycs.smartrecruit.mapper.JobPostMapper;
import com.fycs.smartrecruit.mapper.SysUserMapper;
import com.fycs.smartrecruit.service.DashboardAnalyticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/sys/dashboard")
public class DashboardController {

    @Autowired
    private CvResumeMapper cvResumeMapper;

    @Autowired
    private JobPostMapper jobPostMapper;

    @Autowired
    private BizApplicationMapper bizApplicationMapper;

    @Autowired
    private JobMatchRecordMapper jobMatchRecordMapper;

    @Autowired
    private InterviewEvaluationMapper interviewEvaluationMapper;

    @Autowired
    private SysUserMapper sysUserMapper;

    @Autowired
    private DashboardAnalyticsService dashboardAnalyticsService;

    @GetMapping("/summary")
    public ResultDTO<JSONObject> summary(@RequestAttribute("currentUserId") Long currentUserId) {
        PermissionGuard.requireHrOrAdmin(currentUserId, sysUserMapper);
        JSONObject data = new JSONObject();
        data.set("resumeCount", cvResumeMapper.selectCount(null));
        data.set("jobPostCount", jobPostMapper.selectCount(null));
        data.set("applicationCount", bizApplicationMapper.selectCount(null));
        data.set("matchRecordCount", jobMatchRecordMapper.selectCount(null));
        data.set("interviewEvaluationCount", interviewEvaluationMapper.selectCount(null));
        data.set("avgMatchScore", calculateAvgMatchScore());
        data.set("statusStats", buildStatusStats());
        return ResultDTO.success(data);
    }

    @GetMapping("/interviewStats")
    public ResultDTO<JSONObject> interviewStats(@RequestAttribute("currentUserId") Long currentUserId) {
        PermissionGuard.requireHrOrAdmin(currentUserId, sysUserMapper);
        return ResultDTO.success(dashboardAnalyticsService.interviewStats());
    }

    @GetMapping("/jobFunnel")
    public ResultDTO<JSONObject> jobFunnel(@RequestParam(value = "limit", defaultValue = "10") Integer limit,
                                           @RequestAttribute("currentUserId") Long currentUserId) {
        PermissionGuard.requireHrOrAdmin(currentUserId, sysUserMapper);
        int safeLimit = PageRequestUtil.normalizeLimit(limit, 10, 100);
        JSONObject data = new JSONObject();
        data.set("limit", safeLimit);
        data.set("rows", dashboardAnalyticsService.jobFunnel(safeLimit));
        return ResultDTO.success(data);
    }

    @GetMapping("/conversionMetrics")
    public ResultDTO<JSONObject> conversionMetrics(@RequestAttribute("currentUserId") Long currentUserId) {
        PermissionGuard.requireHrOrAdmin(currentUserId, sysUserMapper);
        return ResultDTO.success(dashboardAnalyticsService.conversionMetrics());
    }

    @GetMapping("/interviewerLeaderboard")
    public ResultDTO<JSONObject> interviewerLeaderboard(@RequestParam(value = "limit", defaultValue = "10") Integer limit,
                                                        @RequestAttribute("currentUserId") Long currentUserId) {
        PermissionGuard.requireHrOrAdmin(currentUserId, sysUserMapper);
        int safeLimit = PageRequestUtil.normalizeLimit(limit, 10, 100);
        JSONObject data = new JSONObject();
        data.set("limit", safeLimit);
        data.set("rows", dashboardAnalyticsService.interviewerLeaderboard(safeLimit));
        return ResultDTO.success(data);
    }

    @GetMapping("/interviewerScoreDispersion")
    public ResultDTO<JSONObject> interviewerScoreDispersion(@RequestParam(value = "limit", defaultValue = "10") Integer limit,
                                                            @RequestAttribute("currentUserId") Long currentUserId) {
        PermissionGuard.requireHrOrAdmin(currentUserId, sysUserMapper);
        int safeLimit = PageRequestUtil.normalizeLimit(limit, 10, 100);
        JSONObject data = new JSONObject();
        data.set("limit", safeLimit);
        data.set("rows", dashboardAnalyticsService.interviewerScoreDispersion(safeLimit));
        return ResultDTO.success(data);
    }

    @GetMapping("/jobOfferConversionRanking")
    public ResultDTO<JSONObject> jobOfferConversionRanking(@RequestParam(value = "limit", defaultValue = "10") Integer limit,
                                                           @RequestAttribute("currentUserId") Long currentUserId) {
        PermissionGuard.requireHrOrAdmin(currentUserId, sysUserMapper);
        int safeLimit = PageRequestUtil.normalizeLimit(limit, 10, 100);
        JSONObject data = new JSONObject();
        data.set("limit", safeLimit);
        data.set("rows", dashboardAnalyticsService.jobOfferConversionRanking(safeLimit));
        return ResultDTO.success(data);
    }

    @GetMapping("/offerQualitySummary")
    public ResultDTO<JSONObject> offerQualitySummary(@RequestAttribute("currentUserId") Long currentUserId) {
        PermissionGuard.requireHrOrAdmin(currentUserId, sysUserMapper);
        return ResultDTO.success(dashboardAnalyticsService.offerQualitySummary());
    }

    @GetMapping("/applicationAgingBuckets")
    public ResultDTO<JSONObject> applicationAgingBuckets(@RequestAttribute("currentUserId") Long currentUserId) {
        PermissionGuard.requireHrOrAdmin(currentUserId, sysUserMapper);
        JSONObject data = new JSONObject();
        data.set("rows", dashboardAnalyticsService.applicationAgingBuckets());
        return ResultDTO.success(data);
    }

    private double calculateAvgMatchScore() {
        List<JobMatchRecord> records = jobMatchRecordMapper.selectList(null);
        if (records.isEmpty()) {
            return 0;
        }
        int total = 0;
        for (JobMatchRecord record : records) {
            total += record.getScore() == null ? 0 : record.getScore();
        }
        return Math.round((total * 100.0d / records.size())) / 100.0d;
    }

    private JSONObject buildStatusStats() {
        JSONObject stats = new JSONObject();
        stats.set(ApplicationStatus.APPLIED, countByStatus(ApplicationStatus.APPLIED));
        stats.set(ApplicationStatus.SCREENING, countByStatus(ApplicationStatus.SCREENING));
        stats.set(ApplicationStatus.INTERVIEW, countByStatus(ApplicationStatus.INTERVIEW));
        stats.set(ApplicationStatus.OFFERED, countByStatus(ApplicationStatus.OFFERED));
        stats.set(ApplicationStatus.REJECTED, countByStatus(ApplicationStatus.REJECTED));
        return stats;
    }

    private Long countByStatus(String status) {
        LambdaQueryWrapper<BizApplication> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BizApplication::getStatus, status);
        return bizApplicationMapper.selectCount(wrapper);
    }
}
