package com.fycs.smartrecruit.controller;

import cn.hutool.json.JSONObject;
import com.fycs.smartrecruit.common.PageRequestUtil;
import com.fycs.smartrecruit.common.PermissionGuard;
import com.fycs.smartrecruit.common.ResultDTO;
import com.fycs.smartrecruit.dto.OfferCandidateConfirmReqDTO;
import com.fycs.smartrecruit.dto.OfferCreateReqDTO;
import com.fycs.smartrecruit.dto.OfferRejectReqDTO;
import com.fycs.smartrecruit.entity.BizOffer;
import com.fycs.smartrecruit.mapper.SysUserMapper;
import com.fycs.smartrecruit.service.OfferService;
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
@RequestMapping("/sys/offer")
public class OfferController {

    @Autowired
    private OfferService offerService;

    @Autowired
    private SysUserMapper sysUserMapper;

    @PostMapping("/create")
    public ResultDTO<BizOffer> create(@RequestBody OfferCreateReqDTO req,
                                      @RequestAttribute("currentUserId") Long currentUserId) {
        PermissionGuard.requireHrOrAdmin(currentUserId, sysUserMapper);
        return ResultDTO.success(offerService.createOffer(req, currentUserId));
    }

    @PostMapping("/submit/{offerId}")
    public ResultDTO<BizOffer> submit(@PathVariable("offerId") Long offerId,
                                      @RequestAttribute("currentUserId") Long currentUserId) {
        PermissionGuard.requireHrOrAdmin(currentUserId, sysUserMapper);
        return ResultDTO.success(offerService.submitOffer(offerId, currentUserId));
    }

    @PostMapping("/approve/{offerId}")
    public ResultDTO<BizOffer> approve(@PathVariable("offerId") Long offerId,
                                       @RequestAttribute("currentUserId") Long currentUserId) {
        PermissionGuard.requireAdmin(currentUserId, sysUserMapper);
        return ResultDTO.success(offerService.approveOffer(offerId, currentUserId));
    }

    @PostMapping("/reject/{offerId}")
    public ResultDTO<BizOffer> reject(@PathVariable("offerId") Long offerId,
                                      @RequestBody(required = false) OfferRejectReqDTO req,
                                      @RequestAttribute("currentUserId") Long currentUserId) {
        PermissionGuard.requireAdmin(currentUserId, sysUserMapper);
        String remark = req == null ? "" : req.getRemark();
        return ResultDTO.success(offerService.rejectOffer(offerId, currentUserId, remark));
    }

    @PostMapping("/issue/{offerId}")
    public ResultDTO<BizOffer> issue(@PathVariable("offerId") Long offerId,
                                     @RequestAttribute("currentUserId") Long currentUserId) {
        PermissionGuard.requireHrOrAdmin(currentUserId, sysUserMapper);
        return ResultDTO.success(offerService.issueOffer(offerId, currentUserId));
    }

    @PostMapping("/candidateConfirm/{offerId}")
    public ResultDTO<BizOffer> candidateConfirm(@PathVariable("offerId") Long offerId,
                                                @RequestBody OfferCandidateConfirmReqDTO req,
                                                @RequestAttribute("currentUserId") Long currentUserId) {
        return ResultDTO.success(offerService.candidateConfirm(offerId, currentUserId, req));
    }

    @GetMapping("/detail/{offerId}")
    public ResultDTO<BizOffer> detail(@PathVariable("offerId") Long offerId,
                                      @RequestAttribute("currentUserId") Long currentUserId) {
        return ResultDTO.success(offerService.detail(offerId, currentUserId));
    }

    @GetMapping("/myList")
    public ResultDTO<JSONObject> myList(@RequestParam(value = "status", required = false) String status,
                                        @RequestParam(value = "pageNo", defaultValue = "1") Integer pageNo,
                                        @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize,
                                        @RequestAttribute("currentUserId") Long currentUserId) {
        PageRequestUtil.PageQuery page = PageRequestUtil.normalize(pageNo, pageSize);
        return ResultDTO.success(offerService.myList(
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
                                      @RequestParam(value = "jobPostId", required = false) Long jobPostId,
                                      @RequestParam(value = "pageNo", defaultValue = "1") Integer pageNo,
                                      @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize,
                                      @RequestAttribute("currentUserId") Long currentUserId) {
        PermissionGuard.requireHrOrAdmin(currentUserId, sysUserMapper);
        PageRequestUtil.PageQuery page = PageRequestUtil.normalize(pageNo, pageSize);
        return ResultDTO.success(offerService.list(
                status,
                candidateUserId,
                jobPostId,
                page.pageNo(),
                page.pageSize(),
                page.offset()
        ));
    }
}
