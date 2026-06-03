package com.fycs.smartrecruit.service;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fycs.smartrecruit.common.ApiErrorCode;
import com.fycs.smartrecruit.common.BizException;
import com.fycs.smartrecruit.common.OfferStatus;
import com.fycs.smartrecruit.common.OnboardingStatus;
import com.fycs.smartrecruit.common.RoleType;
import com.fycs.smartrecruit.dto.OnboardingSubmitReqDTO;
import com.fycs.smartrecruit.entity.BizOffer;
import com.fycs.smartrecruit.entity.BizOnboardingProfile;
import com.fycs.smartrecruit.entity.SysUser;
import com.fycs.smartrecruit.mapper.BizOfferMapper;
import com.fycs.smartrecruit.mapper.BizOnboardingProfileMapper;
import com.fycs.smartrecruit.mapper.SysUserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class OnboardingService {

    @Autowired
    private BizOnboardingProfileMapper bizOnboardingProfileMapper;

    @Autowired
    private BizOfferMapper bizOfferMapper;

    @Autowired
    private SysUserMapper sysUserMapper;

    @Transactional(rollbackFor = Exception.class)
    public BizOnboardingProfile submit(Long offerId, Long currentUserId, OnboardingSubmitReqDTO req) {
        if (req == null) {
            throw badRequest("Request body is required.");
        }
        validateSubmitReq(req);

        BizOffer offer = mustGetOffer(offerId);
        if (!OfferStatus.CANDIDATE_ACCEPTED.equals(offer.getStatus())) {
            throw conflict("Only CANDIDATE_ACCEPTED offer can submit onboarding.");
        }
        if (!currentUserId.equals(offer.getCandidateUserId())) {
            throw forbidden("No permission to submit this onboarding profile.");
        }

        BizOnboardingProfile row = ensureRecordByOffer(offer);
        if (!OnboardingStatus.canMove(row.getStatus(), OnboardingStatus.SUBMITTED)) {
            throw conflict("Current onboarding status does not allow submit: " + row.getStatus());
        }

        row.setRealName(req.getRealName().trim());
        row.setPhone(req.getPhone().trim());
        row.setEmail(req.getEmail().trim());
        row.setIdCardNo(req.getIdCardNo().trim());
        row.setBankAccountName(req.getBankAccountName().trim());
        row.setBankAccountNo(req.getBankAccountNo().trim());
        row.setBankName(req.getBankName().trim());
        row.setEmergencyContactName(req.getEmergencyContactName().trim());
        row.setEmergencyContactPhone(req.getEmergencyContactPhone().trim());
        row.setEducationProofUrl(req.getEducationProofUrl().trim());
        row.setIdentityCardFrontUrl(StrUtil.blankToDefault(req.getIdentityCardFrontUrl(), "").trim());
        row.setIdentityCardBackUrl(StrUtil.blankToDefault(req.getIdentityCardBackUrl(), "").trim());
        row.setAddress(StrUtil.blankToDefault(req.getAddress(), "").trim());
        row.setStatus(OnboardingStatus.SUBMITTED);
        row.setSubmitTime(LocalDateTime.now());
        row.setVerifyUserId(null);
        row.setVerifyTime(null);
        row.setRejectReason("");
        row.setRemark(StrUtil.blankToDefault(req.getRemark(), "").trim());

        bizOnboardingProfileMapper.updateById(row);
        return row;
    }

    @Transactional(rollbackFor = Exception.class)
    public BizOnboardingProfile verify(Long onboardingId, Long currentUserId) {
        BizOnboardingProfile row = mustGet(onboardingId);
        if (!OnboardingStatus.canMove(row.getStatus(), OnboardingStatus.VERIFIED)) {
            throw conflict("Current onboarding status does not allow verify: " + row.getStatus());
        }
        row.setStatus(OnboardingStatus.VERIFIED);
        row.setVerifyUserId(currentUserId);
        row.setVerifyTime(LocalDateTime.now());
        row.setRejectReason("");
        bizOnboardingProfileMapper.updateById(row);
        return row;
    }

    @Transactional(rollbackFor = Exception.class)
    public BizOnboardingProfile reject(Long onboardingId, Long currentUserId, String reason) {
        BizOnboardingProfile row = mustGet(onboardingId);
        if (!OnboardingStatus.canMove(row.getStatus(), OnboardingStatus.REJECTED)) {
            throw conflict("Current onboarding status does not allow reject: " + row.getStatus());
        }
        row.setStatus(OnboardingStatus.REJECTED);
        row.setVerifyUserId(currentUserId);
        row.setVerifyTime(LocalDateTime.now());
        row.setRejectReason(StrUtil.blankToDefault(reason, "").trim());
        bizOnboardingProfileMapper.updateById(row);
        return row;
    }

    public BizOnboardingProfile detailByOffer(Long offerId, Long currentUserId) {
        BizOffer offer = mustGetOffer(offerId);
        BizOnboardingProfile row = ensureRecordByOffer(offer);
        ensureReadPermission(row, currentUserId);
        return row;
    }

    public BizOnboardingProfile detail(Long onboardingId, Long currentUserId) {
        BizOnboardingProfile row = mustGet(onboardingId);
        ensureReadPermission(row, currentUserId);
        return row;
    }

    public JSONObject myList(Long currentUserId, String status, int pageNo, int pageSize, int offset) {
        LambdaQueryWrapper<BizOnboardingProfile> countWrapper = new LambdaQueryWrapper<>();
        countWrapper.eq(BizOnboardingProfile::getCandidateUserId, currentUserId);
        if (StrUtil.isNotBlank(status)) {
            String targetStatus = status.trim();
            if (!OnboardingStatus.isValid(targetStatus)) {
                throw badRequest("Invalid onboarding status.");
            }
            countWrapper.eq(BizOnboardingProfile::getStatus, targetStatus);
        }
        Long total = bizOnboardingProfileMapper.selectCount(countWrapper);

        List<BizOnboardingProfile> rows = List.of();
        if (total != null && total > 0) {
            LambdaQueryWrapper<BizOnboardingProfile> pageWrapper = new LambdaQueryWrapper<>();
            pageWrapper.eq(BizOnboardingProfile::getCandidateUserId, currentUserId);
            if (StrUtil.isNotBlank(status)) {
                pageWrapper.eq(BizOnboardingProfile::getStatus, status.trim());
            }
            pageWrapper.orderByDesc(BizOnboardingProfile::getUpdateTime)
                    .orderByDesc(BizOnboardingProfile::getId)
                    .last("limit " + offset + "," + pageSize);
            rows = bizOnboardingProfileMapper.selectList(pageWrapper);
        }

        JSONObject result = new JSONObject();
        result.set("total", total == null ? 0 : total);
        result.set("pageNo", pageNo);
        result.set("pageSize", pageSize);
        result.set("records", rows);
        return result;
    }

    public JSONObject list(String status, Long candidateUserId, int pageNo, int pageSize, int offset) {
        LambdaQueryWrapper<BizOnboardingProfile> countWrapper = new LambdaQueryWrapper<>();
        if (StrUtil.isNotBlank(status)) {
            String targetStatus = status.trim();
            if (!OnboardingStatus.isValid(targetStatus)) {
                throw badRequest("Invalid onboarding status.");
            }
            countWrapper.eq(BizOnboardingProfile::getStatus, targetStatus);
        }
        if (candidateUserId != null) {
            countWrapper.eq(BizOnboardingProfile::getCandidateUserId, candidateUserId);
        }
        Long total = bizOnboardingProfileMapper.selectCount(countWrapper);

        List<BizOnboardingProfile> rows = List.of();
        if (total != null && total > 0) {
            LambdaQueryWrapper<BizOnboardingProfile> pageWrapper = new LambdaQueryWrapper<>();
            if (StrUtil.isNotBlank(status)) {
                pageWrapper.eq(BizOnboardingProfile::getStatus, status.trim());
            }
            if (candidateUserId != null) {
                pageWrapper.eq(BizOnboardingProfile::getCandidateUserId, candidateUserId);
            }
            pageWrapper.orderByDesc(BizOnboardingProfile::getUpdateTime)
                    .orderByDesc(BizOnboardingProfile::getId)
                    .last("limit " + offset + "," + pageSize);
            rows = bizOnboardingProfileMapper.selectList(pageWrapper);
        }

        JSONObject result = new JSONObject();
        result.set("total", total == null ? 0 : total);
        result.set("pageNo", pageNo);
        result.set("pageSize", pageSize);
        result.set("records", rows);
        return result;
    }

    @Transactional(rollbackFor = Exception.class)
    public BizOnboardingProfile ensureRecordByOffer(BizOffer offer) {
        LambdaQueryWrapper<BizOnboardingProfile> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BizOnboardingProfile::getOfferId, offer.getId()).last("limit 1");
        BizOnboardingProfile existing = bizOnboardingProfileMapper.selectOne(wrapper);
        if (existing != null) {
            return existing;
        }
        BizOnboardingProfile row = new BizOnboardingProfile();
        row.setOfferId(offer.getId());
        row.setCandidateUserId(offer.getCandidateUserId());
        row.setStatus(OnboardingStatus.PENDING_SUBMISSION);
        row.setRealName("");
        row.setPhone("");
        row.setEmail("");
        row.setIdCardNo("");
        row.setBankAccountName("");
        row.setBankAccountNo("");
        row.setBankName("");
        row.setEmergencyContactName("");
        row.setEmergencyContactPhone("");
        row.setEducationProofUrl("");
        row.setIdentityCardFrontUrl("");
        row.setIdentityCardBackUrl("");
        row.setAddress("");
        row.setRejectReason("");
        row.setRemark("");
        bizOnboardingProfileMapper.insert(row);
        return row;
    }

    public void ensureRecordByOfferIdIfAccepted(Long offerId) {
        BizOffer offer = mustGetOffer(offerId);
        if (OfferStatus.CANDIDATE_ACCEPTED.equals(offer.getStatus())) {
            ensureRecordByOffer(offer);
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
        if (offer.getCandidateUserId() == null) {
            throw badRequest("Offer candidate is invalid.");
        }
        return offer;
    }

    private BizOnboardingProfile mustGet(Long onboardingId) {
        if (onboardingId == null) {
            throw badRequest("onboardingId is required.");
        }
        BizOnboardingProfile row = bizOnboardingProfileMapper.selectById(onboardingId);
        if (row == null) {
            throw notFound("Onboarding profile not found.");
        }
        return row;
    }

    private void ensureReadPermission(BizOnboardingProfile row, Long currentUserId) {
        SysUser user = sysUserMapper.selectById(currentUserId);
        if (user == null) {
            throw notFound("User not found.");
        }
        if (RoleType.isHrOrAdmin(user.getRoleType())) {
            return;
        }
        if (!currentUserId.equals(row.getCandidateUserId())) {
            throw forbidden("No permission to access this onboarding profile.");
        }
    }

    private void validateSubmitReq(OnboardingSubmitReqDTO req) {
        if (StrUtil.isBlank(req.getRealName())
                || StrUtil.isBlank(req.getPhone())
                || StrUtil.isBlank(req.getEmail())
                || StrUtil.isBlank(req.getIdCardNo())
                || StrUtil.isBlank(req.getBankAccountName())
                || StrUtil.isBlank(req.getBankAccountNo())
                || StrUtil.isBlank(req.getBankName())
                || StrUtil.isBlank(req.getEmergencyContactName())
                || StrUtil.isBlank(req.getEmergencyContactPhone())
                || StrUtil.isBlank(req.getEducationProofUrl())) {
            throw badRequest("Required fields are missing in onboarding submit payload.");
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
