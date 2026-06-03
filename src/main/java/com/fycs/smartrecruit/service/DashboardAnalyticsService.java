package com.fycs.smartrecruit.service;

import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fycs.smartrecruit.common.ApplicationStatus;
import com.fycs.smartrecruit.entity.BizApplication;
import com.fycs.smartrecruit.entity.InterviewEvaluation;
import com.fycs.smartrecruit.entity.JobMatchRecord;
import com.fycs.smartrecruit.entity.JobPost;
import com.fycs.smartrecruit.entity.SysUser;
import com.fycs.smartrecruit.mapper.BizApplicationMapper;
import com.fycs.smartrecruit.mapper.InterviewEvaluationMapper;
import com.fycs.smartrecruit.mapper.JobMatchRecordMapper;
import com.fycs.smartrecruit.mapper.JobPostMapper;
import com.fycs.smartrecruit.mapper.SysUserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class DashboardAnalyticsService {

    @Autowired
    private InterviewEvaluationMapper interviewEvaluationMapper;

    @Autowired
    private JobPostMapper jobPostMapper;

    @Autowired
    private BizApplicationMapper bizApplicationMapper;

    @Autowired
    private JobMatchRecordMapper jobMatchRecordMapper;

    @Autowired
    private SysUserMapper sysUserMapper;

    public JSONObject interviewStats() {
        List<InterviewEvaluation> rows = interviewEvaluationMapper.selectList(null);
        JSONObject result = new JSONObject();
        if (rows.isEmpty()) {
            result.set("evaluationCount", 0);
            result.set("avgTechnicalScore", 0);
            result.set("avgCommunicationScore", 0);
            result.set("avgPotentialScore", 0);
            result.set("avgOverallScore", 0);
            return result;
        }

        int technicalTotal = 0;
        int communicationTotal = 0;
        int potentialTotal = 0;
        for (InterviewEvaluation row : rows) {
            technicalTotal += safeScore(row.getTechnicalScore());
            communicationTotal += safeScore(row.getCommunicationScore());
            potentialTotal += safeScore(row.getPotentialScore());
        }

        int count = rows.size();
        double avgTechnical = round2(technicalTotal * 1.0 / count);
        double avgCommunication = round2(communicationTotal * 1.0 / count);
        double avgPotential = round2(potentialTotal * 1.0 / count);
        double avgOverall = round2((avgTechnical + avgCommunication + avgPotential) / 3.0);

        result.set("evaluationCount", count);
        result.set("avgTechnicalScore", avgTechnical);
        result.set("avgCommunicationScore", avgCommunication);
        result.set("avgPotentialScore", avgPotential);
        result.set("avgOverallScore", avgOverall);
        return result;
    }

    public JSONArray jobFunnel(int limit) {
        List<JobPost> allJobs = jobPostMapper.selectList(new LambdaQueryWrapper<JobPost>()
                .orderByDesc(JobPost::getCreateTime)
                .orderByDesc(JobPost::getId));
        if (allJobs.isEmpty()) {
            return new JSONArray();
        }

        Map<Long, List<BizApplication>> appByJob = groupApplicationsByJob();
        Map<Long, List<JobMatchRecord>> matchByJob = groupMatchByJob();

        List<JSONObject> funnelRows = new ArrayList<>();
        for (JobPost job : allJobs) {
            List<BizApplication> apps = appByJob.getOrDefault(job.getId(), List.of());
            List<JobMatchRecord> matches = matchByJob.getOrDefault(job.getId(), List.of());

            JSONObject row = new JSONObject();
            row.set("jobPostId", job.getId());
            row.set("jobTitle", job.getTitle());
            row.set("applicationCount", apps.size());
            row.set("appliedCount", countStatus(apps, ApplicationStatus.APPLIED));
            row.set("screeningCount", countStatus(apps, ApplicationStatus.SCREENING));
            row.set("interviewCount", countStatus(apps, ApplicationStatus.INTERVIEW));
            row.set("offeredCount", countStatus(apps, ApplicationStatus.OFFERED));
            row.set("rejectedCount", countStatus(apps, ApplicationStatus.REJECTED));
            row.set("avgMatchScore", calculateAvgMatchScore(matches));
            funnelRows.add(row);
        }

        funnelRows.sort(Comparator.comparingInt((JSONObject o) -> o.getInt("applicationCount")).reversed()
                .thenComparingLong(o -> o.getLong("jobPostId")));

        JSONArray result = new JSONArray();
        int size = Math.min(limit, funnelRows.size());
        for (int i = 0; i < size; i++) {
            result.add(funnelRows.get(i));
        }
        return result;
    }

    public JSONObject conversionMetrics() {
        Map<String, Integer> statusCounts = loadStatusCountMap();
        int applied = statusCounts.getOrDefault(ApplicationStatus.APPLIED, 0);
        int screening = statusCounts.getOrDefault(ApplicationStatus.SCREENING, 0);
        int interview = statusCounts.getOrDefault(ApplicationStatus.INTERVIEW, 0);
        int offered = statusCounts.getOrDefault(ApplicationStatus.OFFERED, 0);
        int rejected = statusCounts.getOrDefault(ApplicationStatus.REJECTED, 0);
        int total = applied + screening + interview + offered + rejected;

        JSONObject statusCount = new JSONObject();
        statusCount.set(ApplicationStatus.APPLIED, applied);
        statusCount.set(ApplicationStatus.SCREENING, screening);
        statusCount.set(ApplicationStatus.INTERVIEW, interview);
        statusCount.set(ApplicationStatus.OFFERED, offered);
        statusCount.set(ApplicationStatus.REJECTED, rejected);

        JSONObject funnelRate = new JSONObject();
        funnelRate.set("screeningRate", rate(screening, total));
        funnelRate.set("interviewRate", rate(interview, total));
        funnelRate.set("offerRate", rate(offered, total));
        funnelRate.set("rejectRate", rate(rejected, total));

        JSONObject data = new JSONObject();
        data.set("totalApplications", total);
        data.set("statusCount", statusCount);
        data.set("funnelRate", funnelRate);
        return data;
    }

    public JSONArray interviewerLeaderboard(int limit) {
        List<InterviewEvaluation> rows = interviewEvaluationMapper.selectList(null);
        Map<Long, List<InterviewEvaluation>> evalMap = new LinkedHashMap<>();
        for (InterviewEvaluation row : rows) {
            Long interviewerUserId = row.getInterviewerUserId();
            if (interviewerUserId == null) {
                continue;
            }
            evalMap.computeIfAbsent(interviewerUserId, k -> new ArrayList<>()).add(row);
        }

        List<Long> userIds = new ArrayList<>(evalMap.keySet());
        Map<Long, SysUser> userMap = new HashMap<>();
        if (!userIds.isEmpty()) {
            List<SysUser> users = sysUserMapper.selectBatchIds(userIds);
            for (SysUser user : users) {
                userMap.put(user.getId(), user);
            }
        }

        List<JSONObject> items = new ArrayList<>();
        for (Map.Entry<Long, List<InterviewEvaluation>> entry : evalMap.entrySet()) {
            Long userId = entry.getKey();
            List<InterviewEvaluation> evaluations = entry.getValue();
            int count = evaluations.size();
            int techTotal = 0;
            int commTotal = 0;
            int potentialTotal = 0;
            for (InterviewEvaluation evaluation : evaluations) {
                techTotal += safeScore(evaluation.getTechnicalScore());
                commTotal += safeScore(evaluation.getCommunicationScore());
                potentialTotal += safeScore(evaluation.getPotentialScore());
            }

            double avgTech = round2(techTotal * 1.0 / count);
            double avgComm = round2(commTotal * 1.0 / count);
            double avgPotential = round2(potentialTotal * 1.0 / count);
            double avgOverall = round2((avgTech + avgComm + avgPotential) / 3.0);

            SysUser user = userMap.get(userId);
            JSONObject item = new JSONObject();
            item.set("interviewerUserId", userId);
            item.set("interviewerName", user == null ? "" : user.getUsername());
            item.set("evaluationCount", count);
            item.set("avgTechnicalScore", avgTech);
            item.set("avgCommunicationScore", avgComm);
            item.set("avgPotentialScore", avgPotential);
            item.set("avgOverallScore", avgOverall);
            items.add(item);
        }

        items.sort(Comparator.comparingInt((JSONObject o) -> o.getInt("evaluationCount")).reversed()
                .thenComparing((JSONObject o) -> o.getDouble("avgOverallScore"), Comparator.reverseOrder())
                .thenComparingLong(o -> o.getLong("interviewerUserId")));

        JSONArray result = new JSONArray();
        int size = Math.min(limit, items.size());
        for (int i = 0; i < size; i++) {
            result.add(items.get(i));
        }
        return result;
    }

    public JSONArray interviewerScoreDispersion(int limit) {
        List<InterviewEvaluation> rows = interviewEvaluationMapper.selectList(null);
        Map<Long, List<InterviewEvaluation>> evalMap = new LinkedHashMap<>();
        for (InterviewEvaluation row : rows) {
            Long interviewerUserId = row.getInterviewerUserId();
            if (interviewerUserId == null) {
                continue;
            }
            evalMap.computeIfAbsent(interviewerUserId, k -> new ArrayList<>()).add(row);
        }

        List<Long> userIds = new ArrayList<>(evalMap.keySet());
        Map<Long, SysUser> userMap = new HashMap<>();
        if (!userIds.isEmpty()) {
            List<SysUser> users = sysUserMapper.selectBatchIds(userIds);
            for (SysUser user : users) {
                userMap.put(user.getId(), user);
            }
        }

        List<JSONObject> items = new ArrayList<>();
        for (Map.Entry<Long, List<InterviewEvaluation>> entry : evalMap.entrySet()) {
            Long userId = entry.getKey();
            List<InterviewEvaluation> evaluations = entry.getValue();
            if (evaluations.isEmpty()) {
                continue;
            }

            double techMean = meanByType(evaluations, "tech");
            double commMean = meanByType(evaluations, "comm");
            double potentialMean = meanByType(evaluations, "potential");

            double techStd = stdByType(evaluations, techMean, "tech");
            double commStd = stdByType(evaluations, commMean, "comm");
            double potentialStd = stdByType(evaluations, potentialMean, "potential");
            double overallStd = round2((techStd + commStd + potentialStd) / 3.0);

            SysUser user = userMap.get(userId);
            JSONObject item = new JSONObject();
            item.set("interviewerUserId", userId);
            item.set("interviewerName", user == null ? "" : user.getUsername());
            item.set("evaluationCount", evaluations.size());
            item.set("technicalStd", techStd);
            item.set("communicationStd", commStd);
            item.set("potentialStd", potentialStd);
            item.set("overallStd", overallStd);
            items.add(item);
        }

        items.sort((a, b) -> {
            int c = Double.compare(b.getDouble("overallStd"), a.getDouble("overallStd"));
            if (c != 0) {
                return c;
            }
            c = Integer.compare(b.getInt("evaluationCount"), a.getInt("evaluationCount"));
            if (c != 0) {
                return c;
            }
            return Long.compare(a.getLong("interviewerUserId"), b.getLong("interviewerUserId"));
        });

        JSONArray result = new JSONArray();
        int size = Math.min(limit, items.size());
        for (int i = 0; i < size; i++) {
            result.add(items.get(i));
        }
        return result;
    }

    public JSONArray jobOfferConversionRanking(int limit) {
        List<JobPost> allJobs = jobPostMapper.selectList(new LambdaQueryWrapper<JobPost>()
                .orderByDesc(JobPost::getCreateTime)
                .orderByDesc(JobPost::getId));
        if (allJobs.isEmpty()) {
            return new JSONArray();
        }

        Map<Long, List<BizApplication>> appByJob = groupApplicationsByJob();
        List<JSONObject> rows = new ArrayList<>();
        for (JobPost job : allJobs) {
            List<BizApplication> apps = appByJob.getOrDefault(job.getId(), List.of());
            if (apps.isEmpty()) {
                continue;
            }

            int total = apps.size();
            int offered = countStatus(apps, ApplicationStatus.OFFERED);
            int interview = countStatus(apps, ApplicationStatus.INTERVIEW);
            int rejected = countStatus(apps, ApplicationStatus.REJECTED);

            JSONObject item = new JSONObject();
            item.set("jobPostId", job.getId());
            item.set("jobTitle", job.getTitle());
            item.set("applicationCount", total);
            item.set("interviewCount", interview);
            item.set("offeredCount", offered);
            item.set("rejectedCount", rejected);
            item.set("offerConversionRate", rate(offered, total));
            rows.add(item);
        }

        rows.sort((a, b) -> {
            int c = Double.compare(b.getDouble("offerConversionRate"), a.getDouble("offerConversionRate"));
            if (c != 0) {
                return c;
            }
            c = Integer.compare(b.getInt("offeredCount"), a.getInt("offeredCount"));
            if (c != 0) {
                return c;
            }
            c = Integer.compare(b.getInt("applicationCount"), a.getInt("applicationCount"));
            if (c != 0) {
                return c;
            }
            return Long.compare(a.getLong("jobPostId"), b.getLong("jobPostId"));
        });

        JSONArray result = new JSONArray();
        int size = Math.min(limit, rows.size());
        for (int i = 0; i < size; i++) {
            result.add(rows.get(i));
        }
        return result;
    }

    public JSONObject offerQualitySummary() {
        Map<String, Integer> statusCounts = loadStatusCountMap();
        int applied = statusCounts.getOrDefault(ApplicationStatus.APPLIED, 0);
        int screening = statusCounts.getOrDefault(ApplicationStatus.SCREENING, 0);
        int interview = statusCounts.getOrDefault(ApplicationStatus.INTERVIEW, 0);
        int offered = statusCounts.getOrDefault(ApplicationStatus.OFFERED, 0);
        int rejected = statusCounts.getOrDefault(ApplicationStatus.REJECTED, 0);
        int total = applied + screening + interview + offered + rejected;

        JSONObject data = new JSONObject();
        data.set("totalApplications", total);
        data.set("offeredCount", offered);
        data.set("rejectedCount", rejected);
        data.set("interviewCount", interview);
        data.set("screeningCount", screening);
        data.set("offerRate", rate(offered, total));
        data.set("rejectRate", rate(rejected, total));
        data.set("offerRejectDelta", offered - rejected);
        data.set("activePipelineCount", interview + screening + applied);
        return data;
    }

    public JSONArray applicationAgingBuckets() {
        List<BizApplication> apps = bizApplicationMapper.selectList(null);
        int b0to3 = 0;
        int b4to7 = 0;
        int b8to14 = 0;
        int b15Plus = 0;

        LocalDateTime now = LocalDateTime.now();
        for (BizApplication app : apps) {
            LocalDateTime baseTime = app.getUpdateTime() == null ? app.getCreateTime() : app.getUpdateTime();
            long ageDays = baseTime == null ? 0 : Math.max(0, ChronoUnit.DAYS.between(baseTime, now));
            if (ageDays <= 3) {
                b0to3++;
            } else if (ageDays <= 7) {
                b4to7++;
            } else if (ageDays <= 14) {
                b8to14++;
            } else {
                b15Plus++;
            }
        }

        JSONArray rows = new JSONArray();
        rows.add(new JSONObject().set("bucket", "0-3d").set("count", b0to3));
        rows.add(new JSONObject().set("bucket", "4-7d").set("count", b4to7));
        rows.add(new JSONObject().set("bucket", "8-14d").set("count", b8to14));
        rows.add(new JSONObject().set("bucket", "15d+").set("count", b15Plus));
        return rows;
    }

    private Map<Long, List<BizApplication>> groupApplicationsByJob() {
        Map<Long, List<BizApplication>> appByJob = new HashMap<>();
        List<BizApplication> apps = bizApplicationMapper.selectList(null);
        for (BizApplication app : apps) {
            Long jobPostId = app.getJobPostId();
            if (jobPostId == null) {
                continue;
            }
            appByJob.computeIfAbsent(jobPostId, k -> new ArrayList<>()).add(app);
        }
        return appByJob;
    }

    private Map<Long, List<JobMatchRecord>> groupMatchByJob() {
        Map<Long, List<JobMatchRecord>> matchByJob = new LinkedHashMap<>();
        List<JobMatchRecord> rows = jobMatchRecordMapper.selectList(null);
        for (JobMatchRecord row : rows) {
            Long jobPostId = row.getJobPostId();
            if (jobPostId == null) {
                continue;
            }
            matchByJob.computeIfAbsent(jobPostId, k -> new ArrayList<>()).add(row);
        }
        return matchByJob;
    }

    private int countStatus(List<BizApplication> apps, String status) {
        int count = 0;
        for (BizApplication app : apps) {
            if (status.equals(app.getStatus())) {
                count++;
            }
        }
        return count;
    }

    private double calculateAvgMatchScore(List<JobMatchRecord> rows) {
        if (rows == null || rows.isEmpty()) {
            return 0;
        }
        int total = 0;
        for (JobMatchRecord row : rows) {
            total += safeScore(row.getScore());
        }
        return round2(total * 1.0 / rows.size());
    }

    private int safeScore(Integer score) {
        if (score == null) {
            return 0;
        }
        return Math.max(0, Math.min(100, score));
    }

    private double round2(double value) {
        return Math.round(value * 100.0d) / 100.0d;
    }

    private double rate(int numerator, int denominator) {
        if (denominator <= 0) {
            return 0;
        }
        return round2(numerator * 100.0d / denominator);
    }

    private Map<String, Integer> loadStatusCountMap() {
        Map<String, Integer> statusCountMap = new HashMap<>();
        List<Map<String, Object>> rows = bizApplicationMapper.selectStatusCounts();
        for (Map<String, Object> row : rows) {
            String status = row.get("status") == null ? "" : String.valueOf(row.get("status"));
            int count = toInt(row.get("cnt"));
            statusCountMap.put(status, count);
        }
        return statusCountMap;
    }

    private int toInt(Object value) {
        if (value == null) {
            return 0;
        }
        if (value instanceof Number number) {
            return number.intValue();
        }
        try {
            return Integer.parseInt(String.valueOf(value));
        } catch (Exception ignored) {
            return 0;
        }
    }

    private double meanByType(List<InterviewEvaluation> rows, String type) {
        if (rows.isEmpty()) {
            return 0;
        }
        double total = 0;
        for (InterviewEvaluation row : rows) {
            total += valueByType(row, type);
        }
        return total / rows.size();
    }

    private double stdByType(List<InterviewEvaluation> rows, double mean, String type) {
        if (rows.isEmpty()) {
            return 0;
        }
        double varianceSum = 0;
        for (InterviewEvaluation row : rows) {
            double value = valueByType(row, type);
            double diff = value - mean;
            varianceSum += diff * diff;
        }
        double variance = varianceSum / rows.size();
        return round2(Math.sqrt(variance));
    }

    private double valueByType(InterviewEvaluation row, String type) {
        if ("tech".equals(type)) {
            return safeScore(row.getTechnicalScore());
        }
        if ("comm".equals(type)) {
            return safeScore(row.getCommunicationScore());
        }
        return safeScore(row.getPotentialScore());
    }
}
