package com.fycs.smartrecruit.service;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fycs.smartrecruit.common.ApiErrorCode;
import com.fycs.smartrecruit.common.ApplicationStatus;
import com.fycs.smartrecruit.common.BizException;
import com.fycs.smartrecruit.common.OfferStatus;
import com.fycs.smartrecruit.common.RoleType;
import com.fycs.smartrecruit.dto.OfferCandidateConfirmReqDTO;
import com.fycs.smartrecruit.dto.OfferCreateReqDTO;
import com.fycs.smartrecruit.entity.BizApplication;
import com.fycs.smartrecruit.entity.BizOffer;
import com.fycs.smartrecruit.entity.SysUser;
import com.fycs.smartrecruit.mapper.BizApplicationMapper;
import com.fycs.smartrecruit.mapper.BizOfferMapper;
import com.fycs.smartrecruit.mapper.SysUserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.List;

@Service
public class OfferService {

    @Autowired
    private BizOfferMapper bizOfferMapper;

    @Autowired
    private BizApplicationMapper bizApplicationMapper;

    @Autowired
    private SysUserMapper sysUserMapper;

    @Autowired
    private OnboardingService onboardingService;

    @Transactional(rollbackFor = Exception.class)
    public BizOffer createOffer(OfferCreateReqDTO req, Long currentUserId) {
        if (req == null || req.getApplicationId() == null || StrUtil.isBlank(req.getOfferTitle())) {
            throw badRequest("applicationId and offerTitle are required.");
        }

        BizApplication application = bizApplicationMapper.selectById(req.getApplicationId());
        if (application == null) {
            throw notFound("Application not found.");
        }
        if (!ApplicationStatus.OFFERED.equals(application.getStatus())) {
            throw conflict("Only OFFERED application can create offer.");
        }
        if (application.getUserId() == null) {
            throw badRequest("Application candidate information is invalid.");
        }

        LambdaQueryWrapper<BizOffer> existingWrapper = new LambdaQueryWrapper<>();
        existingWrapper.eq(BizOffer::getApplicationId, req.getApplicationId()).last("limit 1");
        BizOffer existing = bizOfferMapper.selectOne(existingWrapper);
        if (existing != null) {
            throw conflict("Offer already exists for this application.");
        }

        BizOffer offer = new BizOffer();
        offer.setApplicationId(req.getApplicationId());
        offer.setCandidateUserId(application.getUserId());
        offer.setJobPostId(application.getJobPostId() == null ? application.getJobId() : application.getJobPostId());
        offer.setHrUserId(currentUserId);
        offer.setStatus(OfferStatus.DRAFT);
        offer.setOfferTitle(req.getOfferTitle().trim());
        offer.setOfferContent(StrUtil.blankToDefault(req.getOfferContent(), "").trim());
        offer.setSalaryMonthly(req.getSalaryMonthly());
        offer.setExpectedOnboardDate(parseDate(req.getExpectedOnboardDate()));
        offer.setRemark(StrUtil.blankToDefault(req.getRemark(), "").trim());
        bizOfferMapper.insert(offer);
        return offer;
    }

    @Transactional(rollbackFor = Exception.class)
    public BizOffer submitOffer(Long offerId, Long currentUserId) {
        BizOffer offer = mustGetOffer(offerId);
        ensureCreatorOrAdmin(offer, currentUserId);
        moveStatus(offer, OfferStatus.PENDING_APPROVAL);
        bizOfferMapper.updateById(offer);
        return offer;
    }

    @Transactional(rollbackFor = Exception.class)
    public BizOffer approveOffer(Long offerId, Long currentUserId) {
        BizOffer offer = mustGetOffer(offerId);
        moveStatus(offer, OfferStatus.APPROVED);
        offer.setApproveUserId(currentUserId);
        offer.setApproveTime(LocalDateTime.now());
        bizOfferMapper.updateById(offer);
        return offer;
    }

    @Transactional(rollbackFor = Exception.class)
    public BizOffer rejectOffer(Long offerId, Long currentUserId, String remark) {
        BizOffer offer = mustGetOffer(offerId);
        moveStatus(offer, OfferStatus.REJECTED);
        offer.setApproveUserId(currentUserId);
        offer.setApproveTime(LocalDateTime.now());
        if (StrUtil.isNotBlank(remark)) {
            offer.setRemark(remark.trim());
        }
        bizOfferMapper.updateById(offer);
        return offer;
    }

    @Transactional(rollbackFor = Exception.class)
    public BizOffer issueOffer(Long offerId, Long currentUserId) {
        BizOffer offer = mustGetOffer(offerId);
        ensureCreatorOrAdmin(offer, currentUserId);
        moveStatus(offer, OfferStatus.CANDIDATE_PENDING);
        offer.setIssueTime(LocalDateTime.now());
        bizOfferMapper.updateById(offer);
        return offer;
    }

    @Transactional(rollbackFor = Exception.class)
    public BizOffer candidateConfirm(Long offerId, Long currentUserId, OfferCandidateConfirmReqDTO req) {
        if (req == null || req.getAccept() == null || (req.getAccept() != 0 && req.getAccept() != 1)) {
            throw badRequest("accept is required and must be 0 or 1.");
        }
        BizOffer offer = mustGetOffer(offerId);
        if (!currentUserId.equals(offer.getCandidateUserId())) {
            throw forbidden("No permission to confirm this offer.");
        }
        String target = req.getAccept() == 1 ? OfferStatus.CANDIDATE_ACCEPTED : OfferStatus.CANDIDATE_DECLINED;
        moveStatus(offer, target);
        offer.setCandidateConfirmTime(LocalDateTime.now());
        offer.setCandidateRemark(StrUtil.blankToDefault(req.getRemark(), "").trim());
        bizOfferMapper.updateById(offer);
        if (OfferStatus.CANDIDATE_ACCEPTED.equals(target)) {
            onboardingService.ensureRecordByOfferIdIfAccepted(offer.getId());
        }
        return offer;
    }

    public BizOffer detail(Long offerId, Long currentUserId) {
        BizOffer offer = mustGetOffer(offerId);
        SysUser user = sysUserMapper.selectById(currentUserId);
        if (user == null) {
            throw notFound("User not found.");
        }
        if (RoleType.isCandidate(user.getRoleType()) && !currentUserId.equals(offer.getCandidateUserId())) {
            throw forbidden("No permission to access this offer.");
        }
        return offer;
    }

    public JSONObject myList(Long currentUserId, String status, int pageNo, int pageSize, int offset) {
        validateOptionalStatus(status);

        LambdaQueryWrapper<BizOffer> countWrapper = new LambdaQueryWrapper<>();
        countWrapper.eq(BizOffer::getCandidateUserId, currentUserId);
        if (StrUtil.isNotBlank(status)) {
            countWrapper.eq(BizOffer::getStatus, status.trim());
        }
        Long total = bizOfferMapper.selectCount(countWrapper);

        List<BizOffer> rows = List.of();
        if (total != null && total > 0) {
            LambdaQueryWrapper<BizOffer> pageWrapper = new LambdaQueryWrapper<>();
            pageWrapper.eq(BizOffer::getCandidateUserId, currentUserId);
            if (StrUtil.isNotBlank(status)) {
                pageWrapper.eq(BizOffer::getStatus, status.trim());
            }
            pageWrapper.orderByDesc(BizOffer::getUpdateTime)
                    .orderByDesc(BizOffer::getId)
                    .last("limit " + offset + "," + pageSize);
            rows = bizOfferMapper.selectList(pageWrapper);
        }

        JSONObject result = new JSONObject();
        result.set("total", total == null ? 0 : total);
        result.set("pageNo", pageNo);
        result.set("pageSize", pageSize);
        result.set("records", rows);
        return result;
    }

    public JSONObject list(String status, Long candidateUserId, Long jobPostId, int pageNo, int pageSize, int offset) {
        validateOptionalStatus(status);

        LambdaQueryWrapper<BizOffer> countWrapper = buildListFilter(status, candidateUserId, jobPostId);
        Long total = bizOfferMapper.selectCount(countWrapper);

        List<BizOffer> rows = List.of();
        if (total != null && total > 0) {
            LambdaQueryWrapper<BizOffer> pageWrapper = buildListFilter(status, candidateUserId, jobPostId);
            pageWrapper.orderByDesc(BizOffer::getUpdateTime)
                    .orderByDesc(BizOffer::getId)
                    .last("limit " + offset + "," + pageSize);
            rows = bizOfferMapper.selectList(pageWrapper);
        }

        JSONObject result = new JSONObject();
        result.set("total", total == null ? 0 : total);
        result.set("pageNo", pageNo);
        result.set("pageSize", pageSize);
        result.set("records", rows);
        return result;
    }

    private LambdaQueryWrapper<BizOffer> buildListFilter(String status, Long candidateUserId, Long jobPostId) {
        LambdaQueryWrapper<BizOffer> wrapper = new LambdaQueryWrapper<>();
        if (StrUtil.isNotBlank(status)) {
            wrapper.eq(BizOffer::getStatus, status.trim());
        }
        if (candidateUserId != null) {
            wrapper.eq(BizOffer::getCandidateUserId, candidateUserId);
        }
        if (jobPostId != null) {
            wrapper.eq(BizOffer::getJobPostId, jobPostId);
        }
        return wrapper;
    }

    private void validateOptionalStatus(String status) {
        if (StrUtil.isNotBlank(status) && !OfferStatus.isValid(status.trim())) {
            throw badRequest("Invalid offer status.");
        }
    }

    private BizOffer mustGetOffer(Long offerId) {
        if (offerId == null) {
            throw badRequest("offerId is required.");
        }
        BizOffer offer = bizOfferMapper.selectById(offerId);
        if (offer == null) {
            throw notFound("Offer not found.");
        }
        return offer;
    }

    private void moveStatus(BizOffer offer, String targetStatus) {
        if (!OfferStatus.canMove(offer.getStatus(), targetStatus)) {
            throw conflict("Invalid offer status transition: " + offer.getStatus() + " -> " + targetStatus);
        }
        offer.setStatus(targetStatus);
    }

    private void ensureCreatorOrAdmin(BizOffer offer, Long currentUserId) {
        SysUser user = sysUserMapper.selectById(currentUserId);
        if (user == null) {
            throw notFound("User not found.");
        }
        boolean isAdmin = RoleType.isAdmin(user.getRoleType());
        if (!isAdmin && !currentUserId.equals(offer.getHrUserId())) {
            throw forbidden("No permission to operate this offer.");
        }
    }

    private LocalDate parseDate(String dateStr) {
        if (StrUtil.isBlank(dateStr)) {
            return null;
        }
        try {
            return LocalDate.parse(dateStr.trim());
        } catch (DateTimeParseException e) {
            throw badRequest("expectedOnboardDate format must be yyyy-MM-dd.");
        }
    }

    private BizException badRequest(String message) {
        return new BizException(ApiErrorCode.BAD_REQUEST, message);
    }

    private BizException forbidden(String message) {
        return new BizException(ApiErrorCode.FORBIDDEN, message);
    }

    private BizException notFound(String message) {
        return new BizException(ApiErrorCode.NOT_FOUND, message);
    }

    private BizException conflict(String message) {
        return new BizException(ApiErrorCode.CONFLICT, message);
    }
}
