package com.fycs.smartrecruit.controller;

import cn.hutool.json.JSONObject;
import com.fycs.smartrecruit.common.PageRequestUtil;
import com.fycs.smartrecruit.common.PermissionGuard;
import com.fycs.smartrecruit.common.ResultDTO;
import com.fycs.smartrecruit.dto.TalentPoolBlacklistReqDTO;
import com.fycs.smartrecruit.dto.TalentPoolUpsertReqDTO;
import com.fycs.smartrecruit.entity.BizTalentPool;
import com.fycs.smartrecruit.mapper.SysUserMapper;
import com.fycs.smartrecruit.service.TalentPoolService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/sys/talent")
public class TalentPoolController {

    @Autowired
    private TalentPoolService talentPoolService;

    @Autowired
    private SysUserMapper sysUserMapper;

    @PostMapping("/upsert")
    public ResultDTO<BizTalentPool> upsert(@RequestBody TalentPoolUpsertReqDTO req,
                                           @RequestAttribute("currentUserId") Long currentUserId) {
        PermissionGuard.requireHrOrAdmin(currentUserId, sysUserMapper);
        return ResultDTO.success(talentPoolService.upsert(req, currentUserId));
    }

    @PostMapping("/moveStatus/{poolId}")
    public ResultDTO<BizTalentPool> moveStatus(@PathVariable("poolId") Long poolId,
                                               @RequestParam("status") String status,
                                               @RequestAttribute("currentUserId") Long currentUserId) {
        PermissionGuard.requireHrOrAdmin(currentUserId, sysUserMapper);
        return ResultDTO.success(talentPoolService.moveStatus(poolId, status));
    }

    @PostMapping("/blacklist/{poolId}")
    public ResultDTO<BizTalentPool> blacklist(@PathVariable("poolId") Long poolId,
                                              @RequestBody(required = false) TalentPoolBlacklistReqDTO req,
                                              @RequestAttribute("currentUserId") Long currentUserId) {
        PermissionGuard.requireHrOrAdmin(currentUserId, sysUserMapper);
        String reason = req == null ? "" : req.getReason();
        return ResultDTO.success(talentPoolService.blacklist(poolId, reason));
    }

    @PostMapping("/removeBlacklist/{poolId}")
    public ResultDTO<BizTalentPool> removeBlacklist(@PathVariable("poolId") Long poolId,
                                                    @RequestAttribute("currentUserId") Long currentUserId) {
        PermissionGuard.requireHrOrAdmin(currentUserId, sysUserMapper);
        return ResultDTO.success(talentPoolService.removeBlacklist(poolId));
    }

    @GetMapping("/detail/{poolId}")
    public ResultDTO<BizTalentPool> detail(@PathVariable("poolId") Long poolId,
                                           @RequestAttribute("currentUserId") Long currentUserId) {
        PermissionGuard.requireHrOrAdmin(currentUserId, sysUserMapper);
        return ResultDTO.success(talentPoolService.detail(poolId));
    }

    @GetMapping("/list")
    public ResultDTO<JSONObject> list(@RequestParam(value = "keyword", required = false) String keyword,
                                      @RequestParam(value = "poolStatus", required = false) String poolStatus,
                                      @RequestParam(value = "blacklistFlag", required = false) Integer blacklistFlag,
                                      @RequestParam(value = "ownerUserId", required = false) Long ownerUserId,
                                      @RequestParam(value = "pageNo", defaultValue = "1") Integer pageNo,
                                      @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize,
                                      @RequestAttribute("currentUserId") Long currentUserId) {
        PermissionGuard.requireHrOrAdmin(currentUserId, sysUserMapper);
        PageRequestUtil.PageQuery page = PageRequestUtil.normalize(pageNo, pageSize);
        return ResultDTO.success(talentPoolService.list(
                keyword,
                poolStatus,
                blacklistFlag,
                ownerUserId,
                page.pageNo(),
                page.pageSize(),
                page.offset()
        ));
    }
}
