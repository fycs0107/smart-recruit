package com.fycs.smartrecruit.controller;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import com.fycs.smartrecruit.common.JobPostStatus;
import com.fycs.smartrecruit.common.PageRequestUtil;
import com.fycs.smartrecruit.common.PermissionGuard;
import com.fycs.smartrecruit.common.ResultDTO;
import com.fycs.smartrecruit.dto.JobPostSaveReqDTO;
import com.fycs.smartrecruit.entity.JobPost;
import com.fycs.smartrecruit.mapper.JobPostMapper;
import com.fycs.smartrecruit.mapper.SysUserMapper;
import com.fycs.smartrecruit.service.JobQueryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/sys/job")
public class JobPostController {

    @Autowired
    private JobPostMapper jobPostMapper;

    @Autowired
    private SysUserMapper sysUserMapper;

    @Autowired
    private JobQueryService jobQueryService;

    @PostMapping("/create")
    public ResultDTO<JobPost> createJob(@RequestBody JobPostSaveReqDTO req,
                                        @RequestAttribute("currentUserId") Long currentUserId) {
        PermissionGuard.requireHrOrAdmin(currentUserId, sysUserMapper);
        if (req == null || StrUtil.isBlank(req.getTitle())) {
            return ResultDTO.error("Job title cannot be empty.");
        }
        if (StrUtil.isNotBlank(req.getStatus()) && !JobPostStatus.isValid(req.getStatus())) {
            return ResultDTO.error("Invalid job post status.");
        }

        JobPost jobPost = new JobPost();
        jobPost.setTitle(req.getTitle().trim());
        jobPost.setDescription(StrUtil.blankToDefault(req.getDescription(), "").trim());
        jobPost.setRequiredSkills(StrUtil.blankToDefault(req.getRequiredSkills(), "").trim());
        String status = JobPostStatus.isValid(req.getStatus()) ? req.getStatus() : JobPostStatus.OPEN;
        jobPost.setStatus(status);
        jobPost.setUrgentFlag(req.getUrgentFlag() != null && req.getUrgentFlag() == 1 ? 1 : 0);
        jobPostMapper.insert(jobPost);
        return ResultDTO.success(jobPost);
    }

    @PostMapping("/update/{id}")
    public ResultDTO<JobPost> updateJob(@PathVariable("id") Long id,
                                        @RequestBody JobPostSaveReqDTO req,
                                        @RequestAttribute("currentUserId") Long currentUserId) {
        PermissionGuard.requireHrOrAdmin(currentUserId, sysUserMapper);
        JobPost existing = jobPostMapper.selectById(id);
        if (existing == null) {
            return ResultDTO.error("Job post not found.");
        }
        if (req == null || StrUtil.isBlank(req.getTitle())) {
            return ResultDTO.error("Job title cannot be empty.");
        }
        if (StrUtil.isNotBlank(req.getStatus()) && !JobPostStatus.isValid(req.getStatus())) {
            return ResultDTO.error("Invalid job post status.");
        }

        existing.setTitle(req.getTitle().trim());
        existing.setDescription(StrUtil.blankToDefault(req.getDescription(), "").trim());
        existing.setRequiredSkills(StrUtil.blankToDefault(req.getRequiredSkills(), "").trim());
        if (JobPostStatus.isValid(req.getStatus())) {
            existing.setStatus(req.getStatus());
        }
        if (req.getUrgentFlag() != null) {
            existing.setUrgentFlag(req.getUrgentFlag() == 1 ? 1 : 0);
        }
        jobPostMapper.updateById(existing);
        return ResultDTO.success(existing);
    }

    @PostMapping("/delete/{id}")
    public ResultDTO<Void> deleteJob(@PathVariable("id") Long id,
                                     @RequestAttribute("currentUserId") Long currentUserId) {
        PermissionGuard.requireHrOrAdmin(currentUserId, sysUserMapper);
        JobPost existing = jobPostMapper.selectById(id);
        if (existing == null) {
            return ResultDTO.error("Job post not found.");
        }
        jobPostMapper.deleteById(id);
        return ResultDTO.success();
    }

    @GetMapping("/detail/{id}")
    public ResultDTO<JobPost> detail(@PathVariable("id") Long id) {
        JobPost jobPost = jobPostMapper.selectById(id);
        if (jobPost == null) {
            return ResultDTO.error("Job post not found.");
        }
        return ResultDTO.success(jobPost);
    }

    @GetMapping("/list")
    public ResultDTO<JSONObject> list(@RequestParam(value = "keyword", required = false) String keyword,
                                      @RequestParam(value = "status", required = false) String status,
                                      @RequestParam(value = "urgentOnly", required = false) Integer urgentOnly,
                                      @RequestParam(value = "pageNo", defaultValue = "1") Integer pageNo,
                                      @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize) {
        PageRequestUtil.PageQuery page = PageRequestUtil.normalize(pageNo, pageSize);
        return ResultDTO.success(jobQueryService.list(
                keyword,
                status,
                urgentOnly,
                page.pageNo(),
                page.pageSize(),
                page.offset()
        ));
    }

    @PostMapping("/changeStatus/{id}")
    public ResultDTO<JobPost> changeStatus(@PathVariable("id") Long id,
                                           @RequestParam("status") String status,
                                           @RequestAttribute("currentUserId") Long currentUserId) {
        PermissionGuard.requireHrOrAdmin(currentUserId, sysUserMapper);
        JobPost jobPost = jobPostMapper.selectById(id);
        if (jobPost == null) {
            return ResultDTO.error("Job post not found.");
        }
        if (!JobPostStatus.isValid(status)) {
            return ResultDTO.error("Invalid job post status.");
        }
        jobPost.setStatus(status);
        jobPostMapper.updateById(jobPost);
        return ResultDTO.success(jobPost);
    }

    @PostMapping("/markUrgent/{id}")
    public ResultDTO<JobPost> markUrgent(@PathVariable("id") Long id,
                                         @RequestParam(value = "urgent", defaultValue = "1") Integer urgent,
                                         @RequestAttribute("currentUserId") Long currentUserId) {
        PermissionGuard.requireHrOrAdmin(currentUserId, sysUserMapper);
        JobPost jobPost = jobPostMapper.selectById(id);
        if (jobPost == null) {
            return ResultDTO.error("Job post not found.");
        }
        jobPost.setUrgentFlag(urgent != null && urgent == 1 ? 1 : 0);
        jobPostMapper.updateById(jobPost);
        return ResultDTO.success(jobPost);
    }

    @GetMapping("/matchTop/{jobPostId}")
    public ResultDTO<JSONArray> matchTop(@PathVariable("jobPostId") Long jobPostId,
                                         @RequestParam(value = "limit", defaultValue = "20") Integer limit,
                                         @RequestAttribute("currentUserId") Long currentUserId) {
        PermissionGuard.requireHrOrAdmin(currentUserId, sysUserMapper);
        JobPost jobPost = jobPostMapper.selectById(jobPostId);
        if (jobPost == null) {
            return ResultDTO.error("Job post not found.");
        }

        int safeLimit = PageRequestUtil.normalizeLimit(limit, 20, 100);
        JSONArray result = jobQueryService.matchTop(jobPostId, safeLimit);
        return ResultDTO.success(result);
    }
}
