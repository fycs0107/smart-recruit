package com.fycs.smartrecruit.controller;

import cn.hutool.json.JSONObject;
import com.fycs.smartrecruit.common.PageRequestUtil;
import com.fycs.smartrecruit.common.PermissionGuard;
import com.fycs.smartrecruit.common.ResultDTO;
import com.fycs.smartrecruit.dto.OnboardingReviewReqDTO;
import com.fycs.smartrecruit.dto.OnboardingSubmitReqDTO;
import com.fycs.smartrecruit.entity.BizOnboardingProfile;
import com.fycs.smartrecruit.mapper.SysUserMapper;
import com.fycs.smartrecruit.service.OnboardingService;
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
@RequestMapping("/sys/onboarding")
public class OnboardingController {

    @Autowired
    private OnboardingService onboardingService;

    @Autowired
    private SysUserMapper sysUserMapper;

    @PostMapping("/submit/{offerId}")
    public ResultDTO<BizOnboardingProfile> submit(@PathVariable("offerId") Long offerId,
                                                  @RequestBody OnboardingSubmitReqDTO req,
                                                  @RequestAttribute("currentUserId") Long currentUserId) {
        return ResultDTO.success(onboardingService.submit(offerId, currentUserId, req));
    }

    @PostMapping("/verify/{onboardingId}")
    public ResultDTO<BizOnboardingProfile> verify(@PathVariable("onboardingId") Long onboardingId,
                                                  @RequestAttribute("currentUserId") Long currentUserId) {
        PermissionGuard.requireHrOrAdmin(currentUserId, sysUserMapper);
        return ResultDTO.success(onboardingService.verify(onboardingId, currentUserId));
    }

    @PostMapping("/reject/{onboardingId}")
    public ResultDTO<BizOnboardingProfile> reject(@PathVariable("onboardingId") Long onboardingId,
                                                  @RequestBody(required = false) OnboardingReviewReqDTO req,
                                                  @RequestAttribute("currentUserId") Long currentUserId) {
        PermissionGuard.requireHrOrAdmin(currentUserId, sysUserMapper);
        String reason = req == null ? "" : req.getReason();
        return ResultDTO.success(onboardingService.reject(onboardingId, currentUserId, reason));
    }

    @GetMapping("/detail/{onboardingId}")
    public ResultDTO<BizOnboardingProfile> detail(@PathVariable("onboardingId") Long onboardingId,
                                                  @RequestAttribute("currentUserId") Long currentUserId) {
        return ResultDTO.success(onboardingService.detail(onboardingId, currentUserId));
    }

    @GetMapping("/detailByOffer/{offerId}")
    public ResultDTO<BizOnboardingProfile> detailByOffer(@PathVariable("offerId") Long offerId,
                                                         @RequestAttribute("currentUserId") Long currentUserId) {
        return ResultDTO.success(onboardingService.detailByOffer(offerId, currentUserId));
    }

    @GetMapping("/myList")
    public ResultDTO<JSONObject> myList(@RequestParam(value = "status", required = false) String status,
                                        @RequestParam(value = "pageNo", defaultValue = "1") Integer pageNo,
                                        @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize,
                                        @RequestAttribute("currentUserId") Long currentUserId) {
        PageRequestUtil.PageQuery page = PageRequestUtil.normalize(pageNo, pageSize);
        return ResultDTO.success(onboardingService.myList(
                currentUserId,
                status,
                page.pageNo(),
                page.pageSize(),
                page.offset()
        ));
    }

    @GetMapping("/list")
    public ResultDTO<JSONObject> list(@RequestParam(value = "status", required = false) String status,
                                      @RequestParam(value = "candidateUserId", required = false) Long candidateUserId,
                                      @RequestParam(value = "pageNo", defaultValue = "1") Integer pageNo,
                                      @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize,
                                      @RequestAttribute("currentUserId") Long currentUserId) {
        PermissionGuard.requireHrOrAdmin(currentUserId, sysUserMapper);
        PageRequestUtil.PageQuery page = PageRequestUtil.normalize(pageNo, pageSize);
        return ResultDTO.success(onboardingService.list(
                status,
                candidateUserId,
                page.pageNo(),
                page.pageSize(),
                page.offset()
        ));
    }
}
