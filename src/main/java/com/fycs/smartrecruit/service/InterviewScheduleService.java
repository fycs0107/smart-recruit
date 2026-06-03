package com.fycs.smartrecruit.service;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fycs.smartrecruit.common.ApiErrorCode;
import com.fycs.smartrecruit.common.ApplicationStatus;
import com.fycs.smartrecruit.common.BizException;
import com.fycs.smartrecruit.common.InterviewScheduleStatus;
import com.fycs.smartrecruit.common.RoleType;
import com.fycs.smartrecruit.dto.InterviewScheduleConfirmReqDTO;
import com.fycs.smartrecruit.dto.InterviewScheduleCreateReqDTO;
import com.fycs.smartrecruit.dto.InterviewScheduleNotifyReqDTO;
import com.fycs.smartrecruit.dto.InterviewScheduleUpdateReqDTO;
import com.fycs.smartrecruit.entity.BizApplication;
import com.fycs.smartrecruit.entity.BizInterviewReminderLog;
import com.fycs.smartrecruit.entity.BizInterviewSchedule;
import com.fycs.smartrecruit.entity.SysUser;
import com.fycs.smartrecruit.mapper.BizApplicationMapper;
import com.fycs.smartrecruit.mapper.BizInterviewReminderLogMapper;
import com.fycs.smartrecruit.mapper.BizInterviewScheduleMapper;
import com.fycs.smartrecruit.mapper.SysUserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

@Service
public class InterviewScheduleService {

    private static final DateTimeFormatter DATETIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Autowired
    private BizInterviewScheduleMapper bizInterviewScheduleMapper;

    @Autowired
    private BizApplicationMapper bizApplicationMapper;

    @Autowired
    private SysUserMapper sysUserMapper;

    @Autowired
    private BizInterviewReminderLogMapper bizInterviewReminderLogMapper;

    @Transactional(rollbackFor = Exception.class)
    public BizInterviewSchedule create(InterviewScheduleCreateReqDTO req, Long currentUserId) {
        if (req == null || req.getApplicationId() == null || req.getInterviewerUserId() == null
                || StrUtil.isBlank(req.getScheduledTime())) {
            throw badRequest("applicationId, interviewerUserId and scheduledTime are required.");
        }

        BizApplication application = mustGetApplication(req.getApplicationId());
        validateApplicationStatusForSchedule(application);
        SysUser interviewer = mustGetInterviewer(req.getInterviewerUserId());

        BizInterviewSchedule row = new BizInterviewSchedule();
        row.setApplicationId(application.getId());
        row.setCandidateUserId(application.getUserId());
        row.setInterviewerUserId(interviewer.getId());
        row.setSchedulerUserId(currentUserId);
        row.setScheduledTime(parseDateTime(req.getScheduledTime(), "scheduledTime"));
        row.setDurationMinutes(normalizeDuration(req.getDurationMinutes()));
        row.setMeetingType(normalizeMeetingType(req.getMeetingType()));
        row.setMeetingLink(StrUtil.blankToDefault(req.getMeetingLink(), "").trim());
        row.setMeetingAddress(StrUtil.blankToDefault(req.getMeetingAddress(), "").trim());
        row.setStatus(InterviewScheduleStatus.PENDING);
        row.setCandidateConfirmStatus(InterviewScheduleStatus.CONFIRM_PENDING);
        row.setInterviewerConfirmStatus(InterviewScheduleStatus.CONFIRM_PENDING);
        row.setCandidateNotifyStatus(InterviewScheduleStatus.NOTIFY_PENDING);
        row.setInterviewerNotifyStatus(InterviewScheduleStatus.NOTIFY_PENDING);
        row.setCancelReason("");
        row.setRemark(StrUtil.blankToDefault(req.getRemark(), "").trim());

        bizInterviewScheduleMapper.insert(row);
        return row;
    }

    @Transactional(rollbackFor = Exception.class)
    public BizInterviewSchedule update(Long scheduleId, InterviewScheduleUpdateReqDTO req) {
        if (req == null) {
            throw badRequest("Request body is required.");
        }
        BizInterviewSchedule row = mustGetSchedule(scheduleId);
        ensureActiveSchedule(row);

        boolean scheduleChanged = false;

        if (req.getInterviewerUserId() != null) {
            SysUser interviewer = mustGetInterviewer(req.getInterviewerUserId());
            row.setInterviewerUserId(interviewer.getId());
            row.setInterviewerConfirmStatus(InterviewScheduleStatus.CONFIRM_PENDING);
            row.setInterviewerNotifyStatus(InterviewScheduleStatus.NOTIFY_PENDING);
            scheduleChanged = true;
        }
        if (StrUtil.isNotBlank(req.getScheduledTime())) {
            row.setScheduledTime(parseDateTime(req.getScheduledTime(), "scheduledTime"));
            row.setCandidateConfirmStatus(InterviewScheduleStatus.CONFIRM_PENDING);
            row.setInterviewerConfirmStatus(InterviewScheduleStatus.CONFIRM_PENDING);
            scheduleChanged = true;
        }
        if (req.getDurationMinutes() != null) {
            row.setDurationMinutes(normalizeDuration(req.getDurationMinutes()));
            scheduleChanged = true;
        }
        if (StrUtil.isNotBlank(req.getMeetingType())) {
            row.setMeetingType(normalizeMeetingType(req.getMeetingType()));
            scheduleChanged = true;
        }
        if (req.getMeetingLink() != null) {
            row.setMeetingLink(StrUtil.blankToDefault(req.getMeetingLink(), "").trim());
            scheduleChanged = true;
        }
        if (req.getMeetingAddress() != null) {
            row.setMeetingAddress(StrUtil.blankToDefault(req.getMeetingAddress(), "").trim());
            scheduleChanged = true;
        }
        if (req.getRemark() != null) {
            row.setRemark(StrUtil.blankToDefault(req.getRemark(), "").trim());
        }

        if (scheduleChanged) {
            row.setStatus(InterviewScheduleStatus.PENDING);
            row.setCandidateNotifyStatus(InterviewScheduleStatus.NOTIFY_PENDING);
            row.setInterviewerNotifyStatus(InterviewScheduleStatus.NOTIFY_PENDING);
            row.setCancelReason("");
        }

        bizInterviewScheduleMapper.updateById(row);
        return row;
    }

    @Transactional(rollbackFor = Exception.class)
    public BizInterviewSchedule cancel(Long scheduleId, String reason) {
        BizInterviewSchedule row = mustGetSchedule(scheduleId);
        if (!InterviewScheduleStatus.canMove(row.getStatus(), InterviewScheduleStatus.CANCELLED)) {
            throw conflict("Invalid schedule status transition: " + row.getStatus() + " -> CANCELLED");
        }
        row.setStatus(InterviewScheduleStatus.CANCELLED);
        row.setCancelReason(StrUtil.blankToDefault(reason, "").trim());
        bizInterviewScheduleMapper.updateById(row);
        return row;
    }

    @Transactional(rollbackFor = Exception.class)
    public BizInterviewSchedule confirm(Long scheduleId, Long currentUserId, InterviewScheduleConfirmReqDTO req) {
        if (req == null || req.getAccept() == null || (req.getAccept() != 0 && req.getAccept() != 1)) {
            throw badRequest("accept is required and must be 0 or 1.");
        }
        BizInterviewSchedule row = mustGetSchedule(scheduleId);
        ensureActiveSchedule(row);

        boolean byCandidate = currentUserId.equals(row.getCandidateUserId());
        boolean byInterviewer = currentUserId.equals(row.getInterviewerUserId());
        if (!byCandidate && !byInterviewer) {
            throw forbidden("No permission to confirm this interview schedule.");
        }

        LocalDateTime now = LocalDateTime.now();
        if (req.getAccept() == 1) {
            if (byCandidate) {
                row.setCandidateConfirmStatus(InterviewScheduleStatus.CONFIRM_CONFIRMED);
                row.setCandidateConfirmTime(now);
            } else {
                row.setInterviewerConfirmStatus(InterviewScheduleStatus.CONFIRM_CONFIRMED);
                row.setInterviewerConfirmTime(now);
            }

            if (InterviewScheduleStatus.CONFIRM_CONFIRMED.equals(row.getCandidateConfirmStatus())
                    && InterviewScheduleStatus.CONFIRM_CONFIRMED.equals(row.getInterviewerConfirmStatus())) {
                row.setStatus(InterviewScheduleStatus.CONFIRMED);
            }
        } else {
            if (byCandidate) {
                row.setCandidateConfirmStatus(InterviewScheduleStatus.CONFIRM_DECLINED);
                row.setCandidateConfirmTime(now);
            } else {
                row.setInterviewerConfirmStatus(InterviewScheduleStatus.CONFIRM_DECLINED);
                row.setInterviewerConfirmTime(now);
            }
            row.setStatus(InterviewScheduleStatus.CANCELLED);
            row.setCancelReason(StrUtil.blankToDefault(req.getReason(), "Schedule declined").trim());
        }

        bizInterviewScheduleMapper.updateById(row);
        return row;
    }

    @Transactional(rollbackFor = Exception.class)
    public BizInterviewSchedule markComplete(Long scheduleId) {
        BizInterviewSchedule row = mustGetSchedule(scheduleId);
        if (!InterviewScheduleStatus.canMove(row.getStatus(), InterviewScheduleStatus.COMPLETED)) {
            throw conflict("Invalid schedule status transition: " + row.getStatus() + " -> COMPLETED");
        }
        row.setStatus(InterviewScheduleStatus.COMPLETED);
        bizInterviewScheduleMapper.updateById(row);
        return row;
    }

    @Transactional(rollbackFor = Exception.class)
    public BizInterviewSchedule markNotify(Long scheduleId, InterviewScheduleNotifyReqDTO req) {
        if (req == null || StrUtil.isBlank(req.getTarget())) {
            throw badRequest("target is required.");
        }
        BizInterviewSchedule row = mustGetSchedule(scheduleId);
        ensureActiveSchedule(row);

        String target = req.getTarget().trim().toUpperCase();
        if (!InterviewScheduleStatus.isValidNotifyTarget(target)) {
            throw badRequest("target must be CANDIDATE or INTERVIEWER.");
        }
        int success = req.getSuccess() == null ? 1 : req.getSuccess();
        String notifyStatus = success == 0 ? InterviewScheduleStatus.NOTIFY_FAILED : InterviewScheduleStatus.NOTIFY_SENT;
        LocalDateTime now = LocalDateTime.now();

        if (InterviewScheduleStatus.TARGET_CANDIDATE.equals(target)) {
            row.setCandidateNotifyStatus(notifyStatus);
            row.setCandidateNotifyTime(now);
        } else {
            row.setInterviewerNotifyStatus(notifyStatus);
            row.setInterviewerNotifyTime(now);
        }
        bizInterviewScheduleMapper.updateById(row);
        return row;
    }

    public BizInterviewSchedule detail(Long scheduleId, Long currentUserId) {
        BizInterviewSchedule row = mustGetSchedule(scheduleId);
        ensureScheduleReadable(row, currentUserId);
        return row;
    }

    public JSONObject myList(Long currentUserId, String status, int pageNo, int pageSize, int offset) {
        LambdaQueryWrapper<BizInterviewSchedule> countWrapper = new LambdaQueryWrapper<>();
        countWrapper.and(w -> w.eq(BizInterviewSchedule::getCandidateUserId, currentUserId)
                .or().eq(BizInterviewSchedule::getInterviewerUserId, currentUserId)
                .or().eq(BizInterviewSchedule::getSchedulerUserId, currentUserId));
        if (StrUtil.isNotBlank(status)) {
            String targetStatus = status.trim();
            if (!InterviewScheduleStatus.isValid(targetStatus)) {
                throw badRequest("Invalid schedule status.");
            }
            countWrapper.eq(BizInterviewSchedule::getStatus, targetStatus);
        }
        Long total = bizInterviewScheduleMapper.selectCount(countWrapper);

        List<BizInterviewSchedule> rows = List.of();
        if (total != null && total > 0) {
            LambdaQueryWrapper<BizInterviewSchedule> pageWrapper = new LambdaQueryWrapper<>();
            pageWrapper.and(w -> w.eq(BizInterviewSchedule::getCandidateUserId, currentUserId)
                    .or().eq(BizInterviewSchedule::getInterviewerUserId, currentUserId)
                    .or().eq(BizInterviewSchedule::getSchedulerUserId, currentUserId));
            if (StrUtil.isNotBlank(status)) {
                pageWrapper.eq(BizInterviewSchedule::getStatus, status.trim());
            }
            pageWrapper.orderByDesc(BizInterviewSchedule::getScheduledTime)
                    .orderByDesc(BizInterviewSchedule::getId)
                    .last("limit " + offset + "," + pageSize);
            rows = bizInterviewScheduleMapper.selectList(pageWrapper);
        }

        JSONObject result = new JSONObject();
        result.set("total", total == null ? 0 : total);
        result.set("pageNo", pageNo);
        result.set("pageSize", pageSize);
        result.set("records", rows);
        return result;
    }

    public JSONObject listForHr(Long applicationId, Long candidateUserId, Long interviewerUserId, String status,
                                int pageNo, int pageSize, int offset) {
        LambdaQueryWrapper<BizInterviewSchedule> countWrapper = buildListFilter(
                applicationId, candidateUserId, interviewerUserId, status
        );
        Long total = bizInterviewScheduleMapper.selectCount(countWrapper);

        List<BizInterviewSchedule> rows = List.of();
        if (total != null && total > 0) {
            LambdaQueryWrapper<BizInterviewSchedule> pageWrapper = buildListFilter(
                    applicationId, candidateUserId, interviewerUserId, status
            );
            pageWrapper.orderByDesc(BizInterviewSchedule::getScheduledTime)
                    .orderByDesc(BizInterviewSchedule::getId)
                    .last("limit " + offset + "," + pageSize);
            rows = bizInterviewScheduleMapper.selectList(pageWrapper);
        }

        JSONObject result = new JSONObject();
        result.set("total", total == null ? 0 : total);
        result.set("pageNo", pageNo);
        result.set("pageSize", pageSize);
        result.set("records", rows);
        return result;
    }

    @Transactional(rollbackFor = Exception.class)
    public JSONObject remindUpcoming(Integer hours) {
        int aheadHours = hours == null ? 24 : Math.max(1, Math.min(hours, 168));
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime end = now.plusHours(aheadHours);

        LambdaQueryWrapper<BizInterviewSchedule> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(BizInterviewSchedule::getStatus, InterviewScheduleStatus.PENDING, InterviewScheduleStatus.CONFIRMED)
                .ge(BizInterviewSchedule::getScheduledTime, now)
                .le(BizInterviewSchedule::getScheduledTime, end)
                .orderByAsc(BizInterviewSchedule::getScheduledTime);
        List<BizInterviewSchedule> rows = bizInterviewScheduleMapper.selectList(wrapper);

        int touched = 0;
        for (BizInterviewSchedule row : rows) {
            row.setCandidateNotifyStatus(InterviewScheduleStatus.NOTIFY_SENT);
            row.setInterviewerNotifyStatus(InterviewScheduleStatus.NOTIFY_SENT);
            row.setCandidateNotifyTime(now);
            row.setInterviewerNotifyTime(now);
            bizInterviewScheduleMapper.updateById(row);
            insertReminderLog(row, InterviewScheduleStatus.TARGET_CANDIDATE, "UPCOMING", "SENT");
            insertReminderLog(row, InterviewScheduleStatus.TARGET_INTERVIEWER, "UPCOMING", "SENT");
            touched++;
        }

        JSONObject result = new JSONObject();
        result.set("hours", aheadHours);
        result.set("scheduleCount", rows.size());
        result.set("updatedCount", touched);
        return result;
    }

    @Transactional(rollbackFor = Exception.class)
    public JSONObject remindPendingConfirm(Integer hours) {
        int beforeHours = hours == null ? 6 : Math.max(1, Math.min(hours, 72));
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime end = now.plusHours(beforeHours);

        LambdaQueryWrapper<BizInterviewSchedule> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BizInterviewSchedule::getStatus, InterviewScheduleStatus.PENDING)
                .ge(BizInterviewSchedule::getScheduledTime, now)
                .le(BizInterviewSchedule::getScheduledTime, end)
                .orderByAsc(BizInterviewSchedule::getScheduledTime);
        List<BizInterviewSchedule> rows = bizInterviewScheduleMapper.selectList(wrapper);

        int touched = 0;
        for (BizInterviewSchedule row : rows) {
            if (InterviewScheduleStatus.CONFIRM_PENDING.equals(row.getCandidateConfirmStatus())) {
                row.setCandidateNotifyStatus(InterviewScheduleStatus.NOTIFY_SENT);
                row.setCandidateNotifyTime(now);
                insertReminderLog(row, InterviewScheduleStatus.TARGET_CANDIDATE, "PENDING_CONFIRM", "SENT");
                touched++;
            }
            if (InterviewScheduleStatus.CONFIRM_PENDING.equals(row.getInterviewerConfirmStatus())) {
                row.setInterviewerNotifyStatus(InterviewScheduleStatus.NOTIFY_SENT);
                row.setInterviewerNotifyTime(now);
                insertReminderLog(row, InterviewScheduleStatus.TARGET_INTERVIEWER, "PENDING_CONFIRM", "SENT");
                touched++;
            }
            bizInterviewScheduleMapper.updateById(row);
        }

        JSONObject result = new JSONObject();
        result.set("hours", beforeHours);
        result.set("scheduleCount", rows.size());
        result.set("updatedCount", touched);
        return result;
    }

    public JSONObject exportCalendar(Long scheduleId, Long currentUserId) {
        BizInterviewSchedule row = mustGetSchedule(scheduleId);
        ensureScheduleReadable(row, currentUserId);
        LocalDateTime start = row.getScheduledTime();
        LocalDateTime end = start.plusMinutes(row.getDurationMinutes() == null ? 60 : row.getDurationMinutes());
        ZoneId zone = ZoneId.systemDefault();
        DateTimeFormatter icsTime = DateTimeFormatter.ofPattern("yyyyMMdd'T'HHmmss");

        String meeting = StrUtil.isNotBlank(row.getMeetingLink()) ? row.getMeetingLink() : row.getMeetingAddress();
        String summary = "Interview - Schedule #" + row.getId();
        String description = "applicationId=" + row.getApplicationId()
                + ", meetingType=" + row.getMeetingType()
                + ", meeting=" + StrUtil.blankToDefault(meeting, "N/A");

        String ics = "BEGIN:VCALENDAR\n"
                + "VERSION:2.0\n"
                + "PRODID:-//smart-recruit//interview-schedule//EN\n"
                + "BEGIN:VEVENT\n"
                + "UID:schedule-" + row.getId() + "@smart-recruit\n"
                + "DTSTAMP:" + LocalDateTime.now(zone).format(icsTime) + "\n"
                + "DTSTART:" + start.format(icsTime) + "\n"
                + "DTEND:" + end.format(icsTime) + "\n"
                + "SUMMARY:" + summary + "\n"
                + "DESCRIPTION:" + description + "\n"
                + "LOCATION:" + StrUtil.blankToDefault(meeting, "N/A") + "\n"
                + "END:VEVENT\n"
                + "END:VCALENDAR\n";

        JSONObject result = new JSONObject();
        result.set("scheduleId", row.getId());
        result.set("icsContent", ics);
        return result;
    }

    private LambdaQueryWrapper<BizInterviewSchedule> buildListFilter(Long applicationId, Long candidateUserId,
                                                                     Long interviewerUserId, String status) {
        LambdaQueryWrapper<BizInterviewSchedule> wrapper = new LambdaQueryWrapper<>();
        if (applicationId != null) {
            wrapper.eq(BizInterviewSchedule::getApplicationId, applicationId);
        }
        if (candidateUserId != null) {
            wrapper.eq(BizInterviewSchedule::getCandidateUserId, candidateUserId);
        }
        if (interviewerUserId != null) {
            wrapper.eq(BizInterviewSchedule::getInterviewerUserId, interviewerUserId);
        }
        if (StrUtil.isNotBlank(status)) {
            String targetStatus = status.trim();
            if (!InterviewScheduleStatus.isValid(targetStatus)) {
                throw badRequest("Invalid schedule status.");
            }
            wrapper.eq(BizInterviewSchedule::getStatus, targetStatus);
        }
        return wrapper;
    }

    private BizApplication mustGetApplication(Long applicationId) {
        BizApplication application = bizApplicationMapper.selectById(applicationId);
        if (application == null) {
            throw notFound("Application not found.");
        }
        if (application.getUserId() == null) {
            throw badRequest("Application candidate is invalid.");
        }
        return application;
    }

    private BizInterviewSchedule mustGetSchedule(Long scheduleId) {
        if (scheduleId == null) {
            throw badRequest("scheduleId is required.");
        }
        BizInterviewSchedule row = bizInterviewScheduleMapper.selectById(scheduleId);
        if (row == null) {
            throw notFound("Interview schedule not found.");
        }
        return row;
    }

    private SysUser mustGetInterviewer(Long interviewerUserId) {
        SysUser interviewer = sysUserMapper.selectById(interviewerUserId);
        if (interviewer == null) {
            throw notFound("Interviewer user not found.");
        }
        if (!RoleType.isHrOrAdmin(interviewer.getRoleType())) {
            throw badRequest("Interviewer must be HR/Admin role.");
        }
        return interviewer;
    }

    private void validateApplicationStatusForSchedule(BizApplication application) {
        if (!ApplicationStatus.INTERVIEW.equals(application.getStatus())
                && !ApplicationStatus.OFFERED.equals(application.getStatus())) {
            throw conflict("Only INTERVIEW/OFFERED application can be scheduled.");
        }
    }

    private void ensureActiveSchedule(BizInterviewSchedule row) {
        if (InterviewScheduleStatus.CANCELLED.equals(row.getStatus())
                || InterviewScheduleStatus.COMPLETED.equals(row.getStatus())) {
            throw conflict("Schedule is already " + row.getStatus() + ".");
        }
    }

    private void ensureScheduleReadable(BizInterviewSchedule row, Long currentUserId) {
        SysUser currentUser = sysUserMapper.selectById(currentUserId);
        if (currentUser == null) {
            throw notFound("User not found.");
        }
        if (RoleType.isHrOrAdmin(currentUser.getRoleType())) {
            return;
        }
        if (!currentUserId.equals(row.getCandidateUserId()) && !currentUserId.equals(row.getInterviewerUserId())) {
            throw forbidden("No permission to access this interview schedule.");
        }
    }

    private LocalDateTime parseDateTime(String value, String fieldName) {
        try {
            return LocalDateTime.parse(value.trim(), DATETIME_FORMATTER);
        } catch (DateTimeParseException e) {
            throw badRequest(fieldName + " format must be yyyy-MM-dd HH:mm:ss.");
        }
    }

    private int normalizeDuration(Integer durationMinutes) {
        int value = durationMinutes == null ? 60 : durationMinutes;
        if (value < 15 || value > 480) {
            throw badRequest("durationMinutes must be between 15 and 480.");
        }
        return value;
    }

    private String normalizeMeetingType(String meetingType) {
        String value = StrUtil.blankToDefault(meetingType, InterviewScheduleStatus.MEETING_ONLINE).trim().toUpperCase();
        if (!InterviewScheduleStatus.isValidMeetingType(value)) {
            throw badRequest("meetingType must be ONLINE/OFFLINE/PHONE.");
        }
        return value;
    }

    private void insertReminderLog(BizInterviewSchedule schedule, String target, String reminderType, String sendStatus) {
        BizInterviewReminderLog log = new BizInterviewReminderLog();
        log.setScheduleId(schedule.getId());
        log.setTarget(target);
        log.setReminderType(reminderType);
        log.setSendStatus(sendStatus);
        JSONObject payload = new JSONObject();
        payload.set("applicationId", schedule.getApplicationId());
        payload.set("scheduledTime", schedule.getScheduledTime());
        payload.set("meetingType", schedule.getMeetingType());
        payload.set("status", schedule.getStatus());
        log.setPayloadJson(payload.toString());
        bizInterviewReminderLogMapper.insert(log);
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
