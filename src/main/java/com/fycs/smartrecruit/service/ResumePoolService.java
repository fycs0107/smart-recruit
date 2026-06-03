package com.fycs.smartrecruit.service;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fycs.smartrecruit.entity.BizApplication;
import com.fycs.smartrecruit.entity.CvResume;
import com.fycs.smartrecruit.mapper.BizApplicationMapper;
import com.fycs.smartrecruit.mapper.CvResumeMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class ResumePoolService {

    @Autowired
    private CvResumeMapper cvResumeMapper;

    @Autowired
    private BizApplicationMapper bizApplicationMapper;

    public JSONObject poolSearch(String keyword, String skill, String education, String recentCompany, int pageNo,
                                 int pageSize, int offset) {
        LambdaQueryWrapper<CvResume> countWrapper = buildFilter(keyword, skill, education, recentCompany);
        Long total = cvResumeMapper.selectCount(countWrapper);

        List<CvResume> pageRows = List.of();
        if (total != null && total > 0) {
            LambdaQueryWrapper<CvResume> pageWrapper = buildFilter(keyword, skill, education, recentCompany);
            pageWrapper.orderByDesc(CvResume::getUpdateTime)
                    .orderByDesc(CvResume::getId)
                    .last("limit " + offset + "," + pageSize);
            pageRows = cvResumeMapper.selectList(pageWrapper);
        }

        Map<Long, BizApplication> latestAppMap = batchLoadLatestApplications(pageRows);
        List<JSONObject> records = new ArrayList<>();
        for (CvResume resume : pageRows) {
            records.add(toPoolItem(resume, latestAppMap.get(resume.getId())));
        }

        JSONObject result = new JSONObject();
        result.set("total", total == null ? 0 : total);
        result.set("pageNo", pageNo);
        result.set("pageSize", pageSize);
        result.set("records", records);
        return result;
    }

    private LambdaQueryWrapper<CvResume> buildFilter(String keyword, String skill, String education, String recentCompany) {
        LambdaQueryWrapper<CvResume> wrapper = new LambdaQueryWrapper<>();
        if (StrUtil.isNotBlank(skill)) {
            wrapper.like(CvResume::getCoreSkills, skill.trim());
        }
        if (StrUtil.isNotBlank(education)) {
            wrapper.like(CvResume::getAiParsedJson, education.trim());
        }
        if (StrUtil.isNotBlank(recentCompany)) {
            wrapper.like(CvResume::getAiParsedJson, recentCompany.trim());
        }
        if (StrUtil.isNotBlank(keyword)) {
            String kw = keyword.trim();
            wrapper.and(w -> w.like(CvResume::getCoreSkills, kw)
                    .or().like(CvResume::getAiParsedJson, kw)
                    .or().like(CvResume::getOriginalFileUrl, kw));
        }
        return wrapper;
    }

    private Map<Long, BizApplication> batchLoadLatestApplications(List<CvResume> resumes) {
        List<Long> resumeIds = new ArrayList<>();
        for (CvResume resume : resumes) {
            resumeIds.add(resume.getId());
        }
        if (resumeIds.isEmpty()) {
            return new LinkedHashMap<>();
        }

        LambdaQueryWrapper<BizApplication> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(BizApplication::getResumeId, resumeIds)
                .orderByDesc(BizApplication::getUpdateTime)
                .orderByDesc(BizApplication::getId);
        List<BizApplication> applications = bizApplicationMapper.selectList(wrapper);
        Map<Long, BizApplication> map = new LinkedHashMap<>();
        for (BizApplication app : applications) {
            if (!map.containsKey(app.getResumeId())) {
                map.put(app.getResumeId(), app);
            }
        }
        return map;
    }

    private JSONObject toPoolItem(CvResume resume, BizApplication app) {
        JSONObject parsed = parseResumeJson(resume.getAiParsedJson());
        JSONObject item = new JSONObject();
        item.set("resumeId", resume.getId());
        item.set("userId", resume.getUserId());
        item.set("originalFileUrl", resume.getOriginalFileUrl());
        item.set("coreSkills", StrUtil.blankToDefault(resume.getCoreSkills(), ""));
        item.set("name", parsed.getStr("name", ""));
        item.set("phone", parsed.getStr("phone", ""));
        item.set("education", parsed.getStr("education", ""));
        item.set("recentCompany", parsed.getStr("recentCompany", ""));
        item.set("updateTime", resume.getUpdateTime());
        item.set("latestApplicationId", app == null ? null : app.getId());
        item.set("latestApplicationStatus", app == null ? null : app.getStatus());
        return item;
    }

    private JSONObject parseResumeJson(String aiParsedJson) {
        if (StrUtil.isBlank(aiParsedJson)) {
            return new JSONObject();
        }
        try {
            return JSONUtil.parseObj(aiParsedJson);
        } catch (Exception ignored) {
            return new JSONObject();
        }
    }
}
