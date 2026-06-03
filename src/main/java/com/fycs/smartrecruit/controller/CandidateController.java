package com.fycs.smartrecruit.controller;

import cn.hutool.json.JSONObject;
import com.fycs.smartrecruit.common.JobPostStatus;
import com.fycs.smartrecruit.common.PageRequestUtil;
import com.fycs.smartrecruit.common.ResultDTO;
import com.fycs.smartrecruit.dto.CandidateQuickApplyReqDTO;
import com.fycs.smartrecruit.entity.BizApplication;
import com.fycs.smartrecruit.entity.CvResume;
import com.fycs.smartrecruit.entity.JobPost;
import com.fycs.smartrecruit.mapper.JobPostMapper;
import com.fycs.smartrecruit.service.ApplicationFlowService;
import com.fycs.smartrecruit.service.CandidateQueryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/sys/candidate")
public class CandidateController {

    @Autowired
    private JobPostMapper jobPostMapper;

    @Autowired
    private ApplicationFlowService applicationFlowService;

    @Autowired
    private CandidateQueryService candidateQueryService;

    @GetMapping("/jobs")
    public ResultDTO<JSONObject> jobs(@RequestParam(value = "keyword", required = false) String keyword,
                                      @RequestParam(value = "pageNo", defaultValue = "1") Integer pageNo,
                                      @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize,
                                      @RequestAttribute("currentUserId") Long currentUserId) {
        PageRequestUtil.PageQuery page = PageRequestUtil.normalize(pageNo, pageSize);
        return ResultDTO.success(candidateQueryService.jobs(keyword, page.pageNo(), page.pageSize(), currentUserId));
    }

    @GetMapping("/jobDetail/{jobPostId}")
    public ResultDTO<JSONObject> jobDetail(@PathVariable("jobPostId") Long jobPostId,
                                           @RequestAttribute("currentUserId") Long currentUserId) {
        JSONObject detail = candidateQueryService.jobDetail(jobPostId, currentUserId);
        if (detail == null) {
            return ResultDTO.error("Job post not found.");
        }
        return ResultDTO.success(detail);
    }

    @GetMapping("/recommendJobs")
    public ResultDTO<JSONObject> recommendJobs(@RequestParam(value = "limit", defaultValue = "10") Integer limit,
                                               @RequestAttribute("currentUserId") Long currentUserId) {
        int safeLimit = PageRequestUtil.normalizeLimit(limit, 10, 20);
        JSONObject data = candidateQueryService.recommendJobs(currentUserId, safeLimit);
        if (data == null) {
            return ResultDTO.error("No available resume. Please upload and parse a resume first.");
        }
        return ResultDTO.success(data);
    }

    @PostMapping("/quickApply")
    public ResultDTO<BizApplication> quickApply(@RequestBody CandidateQuickApplyReqDTO req,
                                                @RequestAttribute("currentUserId") Long currentUserId) {
        if (req == null || req.getJobPostId() == null) {
            return ResultDTO.error("jobPostId is required.");
        }
        JobPost jobPost = jobPostMapper.selectById(req.getJobPostId());
        if (jobPost == null) {
            return ResultDTO.error("Job post not found.");
        }
        if (!JobPostStatus.isOpen(jobPost.getStatus())) {
            return ResultDTO.error("Job post is not open for application.");
        }

        CvResume resume = req.getResumeId() == null
                ? applicationFlowService.resolveLatestResume(currentUserId)
                : null;
        Long resumeId = req.getResumeId() == null ? (resume == null ? null : resume.getId()) : req.getResumeId();
        if (resumeId == null) {
            return ResultDTO.error("No available resume. Please upload and parse a resume first.");
        }
        BizApplication application = applicationFlowService.submitApplication(
                currentUserId,
                resumeId,
                req.getJobPostId(),
                "Candidate quick apply"
        );

        return ResultDTO.success(application);
    }

}
