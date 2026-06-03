package com.fycs.smartrecruit.service;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fycs.smartrecruit.common.ApiErrorCode;
import com.fycs.smartrecruit.common.BizException;
import com.fycs.smartrecruit.common.HcRequestStatus;
import com.fycs.smartrecruit.common.RoleType;
import com.fycs.smartrecruit.dto.HcRequestCreateReqDTO;
import com.fycs.smartrecruit.dto.HcRequestUpdateReqDTO;
import com.fycs.smartrecruit.entity.BizHcRequest;
import com.fycs.smartrecruit.entity.SysUser;
import com.fycs.smartrecruit.mapper.BizHcRequestMapper;
import com.fycs.smartrecruit.mapper.SysUserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class HcRequestService {

    private static final DateTimeFormatter REQUEST_NO_TIME = DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS");

    @Autowired
    private BizHcRequestMapper bizHcRequestMapper;

    @Autowired
    private SysUserMapper sysUserMapper;

    @Transactional(rollbackFor = Exception.class)
    public BizHcRequest create(HcRequestCreateReqDTO req, Long currentUserId) {
        validateCreateOrUpdateReq(req == null ? null : req.getJobTitle(),
                req == null ? null : req.getHeadcount(),
                req == null ? null : req.getBudgetMin(),
                req == null ? null : req.getBudgetMax(),
                req == null ? null : req.getManagerApproverUserId(),
                req == null ? null : req.getHrbpApproverUserId());

        BizHcRequest row = new BizHcRequest();
        row.setRequestNo(buildRequestNo(currentUserId));
        row.setDeptId(req.getDeptId());
        row.setRequesterUserId(currentUserId);
        row.setJobTitle(req.getJobTitle().trim());
        row.setLevelName(StrUtil.blankToDefault(req.getLevelName(), "").trim());
        row.setHeadcount(req.getHeadcount());
        row.setBudgetMin(req.getBudgetMin());
        row.setBudgetMax(req.getBudgetMax());
        row.setUrgency(normalizeUrgency(req.getUrgency()));
        row.setReason(StrUtil.blankToDefault(req.getReason(), "").trim());
        row.setStatus(HcRequestStatus.DRAFT);
        row.setManagerApproverUserId(req.getManagerApproverUserId());
        row.setHrbpApproverUserId(req.getHrbpApproverUserId());
        row.setRejectReason("");
        row.setRemark(StrUtil.blankToDefault(req.getRemark(), "").trim());

        validateApprover(row.getManagerApproverUserId(), "managerApproverUserId");
        validateApprover(row.getHrbpApproverUserId(), "hrbpApproverUserId");

        bizHcRequestMapper.insert(row);
        return row;
    }

    @Transactional(rollbackFor = Exception.class)
    public BizHcRequest update(Long requestId, HcRequestUpdateReqDTO req, Long currentUserId) {
        BizHcRequest row = mustGet(requestId);
        requireRequesterOrAdmin(row, currentUserId);
        if (!HcRequestStatus.DRAFT.equals(row.getStatus())) {
            throw conflict("Only DRAFT request can be updated.");
        }

        validateCreateOrUpdateReq(req == null ? null : req.getJobTitle(),
                req == null ? null : req.getHeadcount(),
                req == null ? null : req.getBudgetMin(),
                req == null ? null : req.getBudgetMax(),
                req == null ? null : req.getManagerApproverUserId(),
                req == null ? null : req.getHrbpApproverUserId());

        row.setDeptId(req.getDeptId());
        row.setJobTitle(req.getJobTitle().trim());
        row.setLevelName(StrUtil.blankToDefault(req.getLevelName(), "").trim());
        row.setHeadcount(req.getHeadcount());
        row.setBudgetMin(req.getBudgetMin());
        row.setBudgetMax(req.getBudgetMax());
        row.setUrgency(normalizeUrgency(req.getUrgency()));
        row.setReason(StrUtil.blankToDefault(req.getReason(), "").trim());
        row.setManagerApproverUserId(req.getManagerApproverUserId());
        row.setHrbpApproverUserId(req.getHrbpApproverUserId());
        row.setRemark(StrUtil.blankToDefault(req.getRemark(), "").trim());

        validateApprover(row.getManagerApproverUserId(), "managerApproverUserId");
        validateApprover(row.getHrbpApproverUserId(), "hrbpApproverUserId");

        bizHcRequestMapper.updateById(row);
        return row;
    }

    @Transactional(rollbackFor = Exception.class)
    public BizHcRequest submit(Long requestId, Long currentUserId) {
        BizHcRequest row = mustGet(requestId);
        requireRequesterOrAdmin(row, currentUserId);
        moveStatus(row, HcRequestStatus.PENDING_MANAGER);
        row.setSubmittedTime(LocalDateTime.now());
        row.setRejectReason("");
        bizHcRequestMapper.updateById(row);
        return row;
    }

    @Transactional(rollbackFor = Exception.class)
    public BizHcRequest approve(Long requestId, Long currentUserId) {
        BizHcRequest row = mustGet(requestId);
        boolean admin = isAdmin(currentUserId);
        LocalDateTime now = LocalDateTime.now();

        if (HcRequestStatus.PENDING_MANAGER.equals(row.getStatus())) {
            if (!admin && !currentUserId.equals(row.getManagerApproverUserId())) {
                throw forbidden("Only manager approver can approve this request.");
            }
            moveStatus(row, HcRequestStatus.PENDING_HRBP);
            row.setManagerApproveTime(now);
            row.setRejectReason("");
            bizHcRequestMapper.updateById(row);
            return row;
        }

        if (HcRequestStatus.PENDING_HRBP.equals(row.getStatus())) {
            if (!admin && !currentUserId.equals(row.getHrbpApproverUserId())) {
                throw forbidden("Only HRBP approver can approve this request.");
            }
            moveStatus(row, HcRequestStatus.APPROVED);
            row.setHrbpApproveTime(now);
            row.setRejectReason("");
            bizHcRequestMapper.updateById(row);
            return row;
        }

        throw conflict("Request is not in approvable status.");
    }

    @Transactional(rollbackFor = Exception.class)
    public BizHcRequest reject(Long requestId, Long currentUserId, String reason) {
        BizHcRequest row = mustGet(requestId);
        boolean admin = isAdmin(currentUserId);
        if (HcRequestStatus.PENDING_MANAGER.equals(row.getStatus())) {
            if (!admin && !currentUserId.equals(row.getManagerApproverUserId())) {
                throw forbidden("Only manager approver can reject this request.");
            }
        } else if (HcRequestStatus.PENDING_HRBP.equals(row.getStatus())) {
            if (!admin && !currentUserId.equals(row.getHrbpApproverUserId())) {
                throw forbidden("Only HRBP approver can reject this request.");
            }
        } else {
            throw conflict("Only pending request can be rejected.");
        }

        moveStatus(row, HcRequestStatus.REJECTED);
        row.setRejectReason(StrUtil.blankToDefault(reason, "").trim());
        bizHcRequestMapper.updateById(row);
        return row;
    }

    @Transactional(rollbackFor = Exception.class)
    public BizHcRequest cancel(Long requestId, Long currentUserId, String reason) {
        BizHcRequest row = mustGet(requestId);
        requireRequesterOrAdmin(row, currentUserId);
        if (!HcRequestStatus.DRAFT.equals(row.getStatus())
                && !HcRequestStatus.PENDING_MANAGER.equals(row.getStatus())
                && !HcRequestStatus.PENDING_HRBP.equals(row.getStatus())) {
            throw conflict("Only DRAFT or pending request can be cancelled.");
        }
        moveStatus(row, HcRequestStatus.CANCELLED);
        row.setRejectReason(StrUtil.blankToDefault(reason, "").trim());
        bizHcRequestMapper.updateById(row);
        return row;
    }

    public BizHcRequest detail(Long requestId) {
        return mustGet(requestId);
    }

    public JSONObject myList(Long currentUserId, String status, int pageNo, int pageSize, int offset) {
        LambdaQueryWrapper<BizHcRequest> countWrapper = new LambdaQueryWrapper<>();
        countWrapper.eq(BizHcRequest::getRequesterUserId, currentUserId);
        if (StrUtil.isNotBlank(status)) {
            String targetStatus = status.trim();
            if (!HcRequestStatus.isValid(targetStatus)) {
                throw badRequest("Invalid HC request status.");
            }
            countWrapper.eq(BizHcRequest::getStatus, targetStatus);
        }
        Long total = bizHcRequestMapper.selectCount(countWrapper);

        List<BizHcRequest> rows = List.of();
        if (total != null && total > 0) {
            LambdaQueryWrapper<BizHcRequest> pageWrapper = new LambdaQueryWrapper<>();
            pageWrapper.eq(BizHcRequest::getRequesterUserId, currentUserId);
            if (StrUtil.isNotBlank(status)) {
                pageWrapper.eq(BizHcRequest::getStatus, status.trim());
            }
            pageWrapper.orderByDesc(BizHcRequest::getUpdateTime)
                    .orderByDesc(BizHcRequest::getId)
                    .last("limit " + offset + "," + pageSize);
            rows = bizHcRequestMapper.selectList(pageWrapper);
        }

        JSONObject result = new JSONObject();
        result.set("total", total == null ? 0 : total);
        result.set("pageNo", pageNo);
        result.set("pageSize", pageSize);
        result.set("records", rows);
        return result;
    }

    public JSONObject list(Long requesterUserId, Long approverUserId, Long deptId, String status, int pageNo, int pageSize,
                           int offset) {
        LambdaQueryWrapper<BizHcRequest> countWrapper = buildListFilter(requesterUserId, approverUserId, deptId, status);
        Long total = bizHcRequestMapper.selectCount(countWrapper);

        List<BizHcRequest> rows = List.of();
        if (total != null && total > 0) {
            LambdaQueryWrapper<BizHcRequest> pageWrapper = buildListFilter(requesterUserId, approverUserId, deptId, status);
            pageWrapper.orderByDesc(BizHcRequest::getUpdateTime)
                    .orderByDesc(BizHcRequest::getId)
                    .last("limit " + offset + "," + pageSize);
            rows = bizHcRequestMapper.selectList(pageWrapper);
        }

        JSONObject result = new JSONObject();
        result.set("total", total == null ? 0 : total);
        result.set("pageNo", pageNo);
        result.set("pageSize", pageSize);
        result.set("records", rows);
        return result;
    }

    private LambdaQueryWrapper<BizHcRequest> buildListFilter(Long requesterUserId, Long approverUserId, Long deptId,
                                                             String status) {
        LambdaQueryWrapper<BizHcRequest> wrapper = new LambdaQueryWrapper<>();
        if (requesterUserId != null) {
            wrapper.eq(BizHcRequest::getRequesterUserId, requesterUserId);
        }
        if (approverUserId != null) {
            wrapper.and(w -> w.eq(BizHcRequest::getManagerApproverUserId, approverUserId)
                    .or().eq(BizHcRequest::getHrbpApproverUserId, approverUserId));
        }
        if (deptId != null) {
            wrapper.eq(BizHcRequest::getDeptId, deptId);
        }
        if (StrUtil.isNotBlank(status)) {
            String targetStatus = status.trim();
            if (!HcRequestStatus.isValid(targetStatus)) {
                throw badRequest("Invalid HC request status.");
            }
            wrapper.eq(BizHcRequest::getStatus, targetStatus);
        }
        return wrapper;
    }

    private BizHcRequest mustGet(Long requestId) {
        if (requestId == null) {
            throw badRequest("requestId is required.");
        }
        BizHcRequest row = bizHcRequestMapper.selectById(requestId);
        if (row == null) {
            throw notFound("HC request not found.");
        }
        return row;
    }

    private void validateCreateOrUpdateReq(String jobTitle, Integer headcount, BigDecimal budgetMin, BigDecimal budgetMax,
                                           Long managerApproverUserId, Long hrbpApproverUserId) {
        if (StrUtil.isBlank(jobTitle)) {
            throw badRequest("jobTitle is required.");
        }
        if (headcount == null || headcount < 1 || headcount > 200) {
            throw badRequest("headcount must be between 1 and 200.");
        }
        if (budgetMin == null || budgetMax == null) {
            throw badRequest("budgetMin and budgetMax are required.");
        }
        if (budgetMin.compareTo(BigDecimal.ZERO) < 0
                || budgetMax.compareTo(BigDecimal.ZERO) < 0
                || budgetMin.compareTo(budgetMax) > 0) {
            throw badRequest("budgetMin/budgetMax are invalid.");
        }
        if (managerApproverUserId == null || hrbpApproverUserId == null) {
            throw badRequest("managerApproverUserId and hrbpApproverUserId are required.");
        }
    }

    private void validateApprover(Long userId, String field) {
        SysUser user = sysUserMapper.selectById(userId);
        if (user == null) {
            throw notFound(field + " user not found.");
        }
        if (!RoleType.isHrOrAdmin(user.getRoleType())) {
            throw badRequest(field + " must be HR/Admin role.");
        }
    }

    private String normalizeUrgency(String urgency) {
        String value = StrUtil.blankToDefault(urgency, "MEDIUM").trim().toUpperCase();
        if (!"LOW".equals(value) && !"MEDIUM".equals(value) && !"HIGH".equals(value)) {
            throw badRequest("urgency must be LOW/MEDIUM/HIGH.");
        }
        return value;
    }

    private void moveStatus(BizHcRequest row, String targetStatus) {
        if (!HcRequestStatus.canMove(row.getStatus(), targetStatus)) {
            throw conflict("Invalid HC request status transition: " + row.getStatus() + " -> " + targetStatus);
        }
        row.setStatus(targetStatus);
    }

    private void requireRequesterOrAdmin(BizHcRequest row, Long currentUserId) {
        if (!currentUserId.equals(row.getRequesterUserId()) && !isAdmin(currentUserId)) {
            throw forbidden("No permission to operate this HC request.");
        }
    }

    private boolean isAdmin(Long userId) {
        SysUser user = sysUserMapper.selectById(userId);
        return user != null && RoleType.isAdmin(user.getRoleType());
    }

    private String buildRequestNo(Long currentUserId) {
        return "HC" + REQUEST_NO_TIME.format(LocalDateTime.now()) + currentUserId;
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
