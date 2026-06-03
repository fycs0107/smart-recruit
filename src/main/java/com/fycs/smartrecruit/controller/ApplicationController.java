package com.fycs.smartrecruit.controller;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fycs.smartrecruit.common.ApplicationStatus;
import com.fycs.smartrecruit.common.PageRequestUtil;
import com.fycs.smartrecruit.common.PermissionGuard;
import com.fycs.smartrecruit.common.ResultDTO;
import com.fycs.smartrecruit.dto.ApplicationApplyReqDTO;
import com.fycs.smartrecruit.dto.ApplicationBatchMoveReqDTO;
import com.fycs.smartrecruit.dto.ApplicationCopilotReqDTO;
import com.fycs.smartrecruit.dto.ApplicationMoveReqDTO;
import com.fycs.smartrecruit.entity.BizApplication;
import com.fycs.smartrecruit.entity.BizApplicationLog;
import com.fycs.smartrecruit.mapper.BizApplicationLogMapper;
import com.fycs.smartrecruit.mapper.BizApplicationMapper;
import com.fycs.smartrecruit.mapper.SysUserMapper;
import com.fycs.smartrecruit.service.ApplicationCopilotService;
import com.fycs.smartrecruit.service.ApplicationFlowService;
import com.fycs.smartrecruit.service.ApplicationQueryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/sys/application")
public class ApplicationController {

    @Value("${ai.deepseek.api-key}")
    private String deepSeekApiKey;

    @Value("${ai.deepseek.api-url}")
    private String deepSeekApiUrl;

    @Autowired
    private BizApplicationMapper bizApplicationMapper;

    @Autowired
    private BizApplicationLogMapper bizApplicationLogMapper;

    @Autowired
    private SysUserMapper sysUserMapper;

    @Autowired
    private ApplicationFlowService applicationFlowService;

    @Autowired
    private ApplicationCopilotService applicationCopilotService;

    @Autowired
    private ApplicationQueryService applicationQueryService;

    @PostMapping("/apply")
    public ResultDTO<BizApplication> apply(@RequestBody ApplicationApplyReqDTO req,
                                           @RequestAttribute("currentUserId") Long currentUserId) {
        if (req == null || req.getResumeId() == null || req.getJobPostId() == null) {
            return ResultDTO.error("resumeId and jobPostId are required.");
        }

        BizApplication application = applicationFlowService.submitApplication(
                currentUserId,
                req.getResumeId(),
                req.getJobPostId(),
                "Apply submitted"
        );
        return ResultDTO.success(application);
    }

    @GetMapping("/myList")
    public ResultDTO<JSONObject> myList(@RequestParam(value = "status", required = false) String status,
                                        @RequestParam(value = "pageNo", defaultValue = "1") Integer pageNo,
                                        @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize,
                                        @RequestAttribute("currentUserId") Long currentUserId) {
        if (StrUtil.isNotBlank(status)) {
            if (!ApplicationStatus.isValid(status)) {
                return ResultDTO.error("Invalid application status.");
            }
        }
        PageRequestUtil.PageQuery page = PageRequestUtil.normalize(pageNo, pageSize);
        return ResultDTO.success(applicationQueryService.myList(currentUserId, status, page.pageNo(), page.pageSize()));
    }

    @GetMapping("/kanban")
    public ResultDTO<JSONObject> kanban(@RequestParam(value = "jobPostId", required = false) Long jobPostId,
                                        @RequestAttribute("currentUserId") Long currentUserId) {
        PermissionGuard.requireHrOrAdmin(currentUserId, sysUserMapper);
        return ResultDTO.success(applicationQueryService.kanban(jobPostId));
    }

    @PostMapping("/move")
    public ResultDTO<BizApplication> move(@RequestBody ApplicationMoveReqDTO req,
                                          @RequestAttribute("currentUserId") Long currentUserId) {
        PermissionGuard.requireHrOrAdmin(currentUserId, sysUserMapper);
        if (req == null || req.getApplicationId() == null || StrUtil.isBlank(req.getTargetStatus())) {
            return ResultDTO.error("applicationId and targetStatus are required.");
        }
        BizApplication application = applicationFlowService.moveApplication(
                req.getApplicationId(),
                req.getTargetStatus(),
                currentUserId,
                req.getRemark()
        );
        return ResultDTO.success(application);
    }

    @PostMapping("/batchMove")
    public ResultDTO<JSONObject> batchMove(@RequestBody ApplicationBatchMoveReqDTO req,
                                           @RequestAttribute("currentUserId") Long currentUserId) {
        PermissionGuard.requireHrOrAdmin(currentUserId, sysUserMapper);
        if (req == null || req.getApplicationIds() == null || req.getApplicationIds().isEmpty()
                || StrUtil.isBlank(req.getTargetStatus())) {
            return ResultDTO.error("applicationIds and targetStatus are required.");
        }

        List<BizApplication> moved = applicationFlowService.batchMoveApplications(
                req.getApplicationIds(),
                req.getTargetStatus(),
                currentUserId,
                req.getRemark()
        );

        JSONObject data = new JSONObject();
        data.set("movedCount", moved.size());
        JSONArray ids = new JSONArray();
        for (BizApplication app : moved) {
            ids.add(app.getId());
        }
        data.set("applicationIds", ids);
        data.set("targetStatus", req.getTargetStatus());
        return ResultDTO.success(data);
    }

    @GetMapping("/timeline/{applicationId}")
    public ResultDTO<JSONArray> timeline(@PathVariable("applicationId") Long applicationId,
                                         @RequestAttribute("currentUserId") Long currentUserId) {
        BizApplication application = bizApplicationMapper.selectById(applicationId);
        if (application == null) {
            return ResultDTO.error("Application not found.");
        }
        if (!currentUserId.equals(application.getUserId())
                && !PermissionGuard.isHrOrAdmin(currentUserId, sysUserMapper)) {
            return ResultDTO.error("No permission to access this application timeline.");
        }

        LambdaQueryWrapper<BizApplicationLog> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BizApplicationLog::getApplicationId, applicationId)
                .orderByAsc(BizApplicationLog::getId);
        JSONArray result = new JSONArray();
        for (BizApplicationLog log : bizApplicationLogMapper.selectList(wrapper)) {
            JSONObject item = new JSONObject();
            item.set("id", log.getId());
            item.set("fromStatus", log.getFromStatus());
            item.set("toStatus", log.getToStatus());
            item.set("operatorUserId", log.getOperatorUserId());
            item.set("remark", log.getRemark());
            item.set("createTime", log.getCreateTime());
            result.add(item);
        }
        return ResultDTO.success(result);
    }

    @PostMapping("/generateCopilot")
    public ResultDTO<JSONObject> generateCopilot(@RequestBody ApplicationCopilotReqDTO req,
                                                 @RequestAttribute("currentUserId") Long currentUserId) {
        PermissionGuard.requireHrOrAdmin(currentUserId, sysUserMapper);
        if (req == null || req.getApplicationId() == null) {
            return ResultDTO.error("applicationId is required.");
        }
        return ResultDTO.success(applicationCopilotService.generateCopilot(
                req.getApplicationId(),
                deepSeekApiKey,
                deepSeekApiUrl
        ));
    }
}
