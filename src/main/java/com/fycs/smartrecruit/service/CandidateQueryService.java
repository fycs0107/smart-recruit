package com.fycs.smartrecruit.service;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fycs.smartrecruit.common.JobPostStatus;
import com.fycs.smartrecruit.entity.BizApplication;
import com.fycs.smartrecruit.entity.CvResume;
import com.fycs.smartrecruit.entity.JobPost;
import com.fycs.smartrecruit.mapper.BizApplicationMapper;
import com.fycs.smartrecruit.mapper.CvResumeMapper;
import com.fycs.smartrecruit.mapper.JobPostMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Locale;

@Service
public class CandidateQueryService {

    @Autowired
    private JobPostMapper jobPostMapper;

    @Autowired
    private BizApplicationMapper bizApplicationMapper;

    @Autowired
    private CvResumeMapper cvResumeMapper;

    public JSONObject jobs(String keyword, int pageNo, int pageSize, Long currentUserId) {
        LambdaQueryWrapper<JobPost> countWrapper = buildJobFilter(keyword);
        Long total = jobPostMapper.selectCount(countWrapper);

        JSONArray records = new JSONArray();
        if (total != null && total > 0) {
            int offset = (pageNo - 1) * pageSize;
            LambdaQueryWrapper<JobPost> pageWrapper = buildJobFilter(keyword);
            pageWrapper.orderByDesc(JobPost::getUrgentFlag)
                    .orderByDesc(JobPost::getCreateTime)
                    .orderByDesc(JobPost::getId)
                    .last("limit " + offset + "," + pageSize);
            List<JobPost> pageJobs = jobPostMapper.selectList(pageWrapper);

            Map<Long, BizApplication> applicationMap = batchLoadApplications(currentUserId, pageJobs);
            for (JobPost jobPost : pageJobs) {
                records.add(toJobJson(jobPost, applicationMap.get(jobPost.getId())));
            }
        }

        JSONObject page = new JSONObject();
        page.set("total", total == null ? 0 : total);
        page.set("pageNo", pageNo);
        page.set("pageSize", pageSize);
        page.set("records", records);
        return page;
    }

    public JSONObject jobDetail(Long jobPostId, Long currentUserId) {
        JobPost jobPost = jobPostMapper.selectById(jobPostId);
        if (jobPost == null) {
            return null;
        }
        if (!JobPostStatus.isOpen(jobPost.getStatus())) {
            return null;
        }
        BizApplication application = findApplication(currentUserId, jobPost.getId());
        return toJobJson(jobPost, application);
    }

    public JSONObject recommendJobs(Long currentUserId, int limit) {
        int safeLimit = Math.max(1, Math.min(limit, 20));
        CvResume resume = resolveLatestResume(currentUserId);
        if (resume == null) {
            return null;
        }

        List<String> skillTokens = extractSkillTokens(resume);
        String resumeText = buildResumeText(resume, skillTokens);

        LambdaQueryWrapper<JobPost> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(JobPost::getStatus, JobPostStatus.OPEN)
                .orderByDesc(JobPost::getUrgentFlag)
                .orderByDesc(JobPost::getCreateTime)
                .orderByDesc(JobPost::getId)
                .last("limit 200");
        List<JobPost> openJobs = jobPostMapper.selectList(wrapper);
        Map<Long, BizApplication> applicationMap = batchLoadApplications(currentUserId, openJobs);

        List<RecommendItem> scored = new ArrayList<>();
        for (JobPost jobPost : openJobs) {
            scored.add(scoreJob(jobPost, skillTokens, resumeText, applicationMap.get(jobPost.getId())));
        }

        scored.sort(Comparator.comparingInt(RecommendItem::score).reversed()
                .thenComparing(Comparator.comparingInt(RecommendItem::urgentFlag).reversed())
                .thenComparing(item -> item.jobPost().getId(), Comparator.nullsLast(Comparator.reverseOrder())));

        JSONArray records = new JSONArray();
        for (int i = 0; i < Math.min(safeLimit, scored.size()); i++) {
            records.add(toRecommendJson(scored.get(i)));
        }

        JSONObject result = new JSONObject();
        result.set("resumeId", resume.getId());
        result.set("skillTokens", skillTokens);
        result.set("totalCandidates", openJobs.size());
        result.set("records", records);
        return result;
    }

    private LambdaQueryWrapper<JobPost> buildJobFilter(String keyword) {
        LambdaQueryWrapper<JobPost> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(JobPost::getStatus, JobPostStatus.OPEN);
        if (StrUtil.isNotBlank(keyword)) {
            wrapper.and(w -> w.like(JobPost::getTitle, keyword)
                    .or().like(JobPost::getDescription, keyword)
                    .or().like(JobPost::getRequiredSkills, keyword));
        }
        return wrapper;
    }

    private Map<Long, BizApplication> batchLoadApplications(Long currentUserId, List<JobPost> pageJobs) {
        List<Long> jobPostIds = new ArrayList<>();
        for (JobPost jobPost : pageJobs) {
            if (jobPost.getId() != null) {
                jobPostIds.add(jobPost.getId());
            }
        }
        if (jobPostIds.isEmpty()) {
            return new LinkedHashMap<>();
        }

        LambdaQueryWrapper<BizApplication> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BizApplication::getUserId, currentUserId)
                .in(BizApplication::getJobPostId, jobPostIds)
                .orderByDesc(BizApplication::getId);
        List<BizApplication> rows = bizApplicationMapper.selectList(wrapper);

        Map<Long, BizApplication> applicationMap = new LinkedHashMap<>();
        for (BizApplication row : rows) {
            if (!applicationMap.containsKey(row.getJobPostId())) {
                applicationMap.put(row.getJobPostId(), row);
            }
        }
        return applicationMap;
    }

    private BizApplication findApplication(Long currentUserId, Long jobPostId) {
        LambdaQueryWrapper<BizApplication> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BizApplication::getUserId, currentUserId)
                .eq(BizApplication::getJobPostId, jobPostId)
                .orderByDesc(BizApplication::getId)
                .last("limit 1");
        return bizApplicationMapper.selectOne(wrapper);
    }

    private JSONObject toJobJson(JobPost jobPost, BizApplication application) {
        JSONObject item = new JSONObject();
        item.set("id", jobPost.getId());
        item.set("title", jobPost.getTitle());
        item.set("description", jobPost.getDescription());
        item.set("requiredSkills", jobPost.getRequiredSkills());
        item.set("status", jobPost.getStatus());
        item.set("urgentFlag", jobPost.getUrgentFlag());
        item.set("createTime", jobPost.getCreateTime());
        item.set("applied", application != null);
        item.set("applicationId", application == null ? null : application.getId());
        item.set("applicationStatus", application == null ? null : application.getStatus());
        return item;
    }

    private CvResume resolveLatestResume(Long currentUserId) {
        LambdaQueryWrapper<CvResume> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CvResume::getUserId, currentUserId)
                .orderByDesc(CvResume::getUpdateTime)
                .orderByDesc(CvResume::getId)
                .last("limit 1");
        return cvResumeMapper.selectOne(wrapper);
    }

    private List<String> extractSkillTokens(CvResume resume) {
        LinkedHashSet<String> set = new LinkedHashSet<>();
        appendSkillTokens(set, resume.getCoreSkills());

        if (StrUtil.isNotBlank(resume.getAiParsedJson())) {
            try {
                JSONObject parsed = JSONUtil.parseObj(resume.getAiParsedJson());
                Object coreSkillsObj = parsed.get("coreSkills");
                if (coreSkillsObj instanceof JSONArray array) {
                    for (Object item : array) {
                        appendSkillTokens(set, item == null ? "" : String.valueOf(item));
                    }
                } else {
                    appendSkillTokens(set, parsed.getStr("coreSkills", ""));
                }
            } catch (Exception ignored) {
                // keep best-effort recommendation even if JSON quality is inconsistent
            }
        }
        return new ArrayList<>(set);
    }

    private void appendSkillTokens(LinkedHashSet<String> out, String text) {
        if (StrUtil.isBlank(text)) {
            return;
        }
        String normalized = text.replace('，', ',').replace('|', ',').replace('/', ',').replace('、', ',');
        String[] parts = normalized.split(",");
        for (String part : parts) {
            String token = StrUtil.trim(part);
            if (StrUtil.isBlank(token)) {
                continue;
            }
            token = token.replace("\"", "").replace("'", "").trim();
            if (StrUtil.isBlank(token)) {
                continue;
            }
            token = token.toLowerCase(Locale.ROOT);
            if (token.length() >= 2) {
                out.add(token);
            }
        }
    }

    private String buildResumeText(CvResume resume, List<String> skillTokens) {
        StringBuilder sb = new StringBuilder();
        if (StrUtil.isNotBlank(resume.getCoreSkills())) {
            sb.append(resume.getCoreSkills()).append(' ');
        }
        if (StrUtil.isNotBlank(resume.getAiParsedJson())) {
            sb.append(resume.getAiParsedJson());
        }
        for (String token : skillTokens) {
            sb.append(' ').append(token);
        }
        return sb.toString().toLowerCase(Locale.ROOT);
    }

    private RecommendItem scoreJob(JobPost jobPost, List<String> skillTokens, String resumeText, BizApplication application) {
        String title = StrUtil.blankToDefault(jobPost.getTitle(), "");
        String description = StrUtil.blankToDefault(jobPost.getDescription(), "");
        String requiredSkills = StrUtil.blankToDefault(jobPost.getRequiredSkills(), "");
        String jobText = (title + " " + description + " " + requiredSkills).toLowerCase(Locale.ROOT);

        int overlap = 0;
        int titleHit = 0;
        List<String> hitSkills = new ArrayList<>();
        for (String token : skillTokens) {
            if (jobText.contains(token)) {
                overlap++;
                hitSkills.add(token);
                if (title.toLowerCase(Locale.ROOT).contains(token)) {
                    titleHit++;
                }
            }
        }

        int base = 25;
        int overlapScore = Math.min(60, overlap * 12);
        int titleScore = Math.min(10, titleHit * 5);
        int urgentBonus = jobPost.getUrgentFlag() != null && jobPost.getUrgentFlag() == 1 ? 5 : 0;
        int textRelevance = 0;
        if (resumeText.contains(title.toLowerCase(Locale.ROOT)) && StrUtil.isNotBlank(title)) {
            textRelevance += 5;
        }
        if (resumeText.contains(requiredSkills.toLowerCase(Locale.ROOT)) && StrUtil.isNotBlank(requiredSkills)) {
            textRelevance += 5;
        }

        int appliedPenalty = application == null ? 0 : 15;
        int finalScore = Math.max(0, Math.min(100, base + overlapScore + titleScore + urgentBonus + textRelevance - appliedPenalty));

        StringBuilder reason = new StringBuilder();
        if (!hitSkills.isEmpty()) {
            reason.append("Skills hit: ").append(String.join(",", hitSkills.subList(0, Math.min(3, hitSkills.size())))).append(". ");
        } else {
            reason.append("Low direct skill overlap. ");
        }
        if (jobPost.getUrgentFlag() != null && jobPost.getUrgentFlag() == 1) {
            reason.append("Urgent hiring. ");
        }
        if (application != null) {
            reason.append("Already applied (").append(application.getStatus()).append(").");
        } else {
            reason.append("Not yet applied.");
        }

        return new RecommendItem(jobPost, application, finalScore, reason.toString(), hitSkills,
                jobPost.getUrgentFlag() == null ? 0 : jobPost.getUrgentFlag());
    }

    private JSONObject toRecommendJson(RecommendItem item) {
        JobPost jobPost = item.jobPost();
        BizApplication application = item.application();

        JSONObject json = new JSONObject();
        json.set("id", jobPost.getId());
        json.set("title", jobPost.getTitle());
        json.set("description", jobPost.getDescription());
        json.set("requiredSkills", jobPost.getRequiredSkills());
        json.set("status", jobPost.getStatus());
        json.set("urgentFlag", jobPost.getUrgentFlag());
        json.set("createTime", jobPost.getCreateTime());
        json.set("recommendScore", item.score());
        json.set("reason", item.reason());
        json.set("hitSkills", item.hitSkills());
        json.set("applied", application != null);
        json.set("applicationId", application == null ? null : application.getId());
        json.set("applicationStatus", application == null ? null : application.getStatus());
        return json;
    }

    private record RecommendItem(JobPost jobPost, BizApplication application, int score, String reason,
                                 List<String> hitSkills, int urgentFlag) {
    }
}
