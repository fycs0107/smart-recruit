package com.fycs.smartrecruit.common;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

public final class InterviewScheduleStatus {

    public static final String PENDING = "PENDING";
    public static final String CONFIRMED = "CONFIRMED";
    public static final String CANCELLED = "CANCELLED";
    public static final String COMPLETED = "COMPLETED";

    public static final String CONFIRM_PENDING = "PENDING";
    public static final String CONFIRM_CONFIRMED = "CONFIRMED";
    public static final String CONFIRM_DECLINED = "DECLINED";

    public static final String NOTIFY_PENDING = "PENDING";
    public static final String NOTIFY_SENT = "SENT";
    public static final String NOTIFY_FAILED = "FAILED";

    public static final String MEETING_ONLINE = "ONLINE";
    public static final String MEETING_OFFLINE = "OFFLINE";
    public static final String MEETING_PHONE = "PHONE";

    public static final String TARGET_CANDIDATE = "CANDIDATE";
    public static final String TARGET_INTERVIEWER = "INTERVIEWER";

    private static final Set<String> VALID_STATUSES = Set.of(PENDING, CONFIRMED, CANCELLED, COMPLETED);
    private static final Set<String> VALID_CONFIRM_STATUSES = Set.of(CONFIRM_PENDING, CONFIRM_CONFIRMED, CONFIRM_DECLINED);
    private static final Set<String> VALID_NOTIFY_STATUSES = Set.of(NOTIFY_PENDING, NOTIFY_SENT, NOTIFY_FAILED);
    private static final Set<String> VALID_MEETING_TYPES = Set.of(MEETING_ONLINE, MEETING_OFFLINE, MEETING_PHONE);
    private static final Set<String> VALID_NOTIFY_TARGETS = Set.of(TARGET_CANDIDATE, TARGET_INTERVIEWER);

    private static final Map<String, Set<String>> ALLOWED_TRANSITIONS;

    static {
        Map<String, Set<String>> map = new HashMap<>();
        map.put(PENDING, Set.of(CONFIRMED, CANCELLED));
        map.put(CONFIRMED, Set.of(COMPLETED, CANCELLED));
        map.put(CANCELLED, Set.of());
        map.put(COMPLETED, Set.of());
        ALLOWED_TRANSITIONS = Collections.unmodifiableMap(map);
    }

    private InterviewScheduleStatus() {
    }

    public static boolean isValid(String status) {
        return VALID_STATUSES.contains(status);
    }

    public static boolean isValidConfirmStatus(String status) {
        return VALID_CONFIRM_STATUSES.contains(status);
    }

    public static boolean isValidNotifyStatus(String status) {
        return VALID_NOTIFY_STATUSES.contains(status);
    }

    public static boolean isValidMeetingType(String meetingType) {
        return VALID_MEETING_TYPES.contains(meetingType);
    }

    public static boolean isValidNotifyTarget(String target) {
        return VALID_NOTIFY_TARGETS.contains(target);
    }

    public static boolean canMove(String fromStatus, String toStatus) {
        if (!isValid(toStatus)) {
            return false;
        }
        if (fromStatus == null || !isValid(fromStatus)) {
            return PENDING.equals(toStatus);
        }
        if (fromStatus.equals(toStatus)) {
            return true;
        }
        Set<String> targets = ALLOWED_TRANSITIONS.get(fromStatus);
        return targets != null && targets.contains(toStatus);
    }
}
