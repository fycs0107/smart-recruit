package com.fycs.smartrecruit.common;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

public final class OnboardingStatus {

    public static final String PENDING_SUBMISSION = "PENDING_SUBMISSION";
    public static final String SUBMITTED = "SUBMITTED";
    public static final String VERIFIED = "VERIFIED";
    public static final String REJECTED = "REJECTED";

    private static final Set<String> VALID_STATUSES = Set.of(
            PENDING_SUBMISSION, SUBMITTED, VERIFIED, REJECTED
    );

    private static final Map<String, Set<String>> ALLOWED_TRANSITIONS;

    static {
        Map<String, Set<String>> map = new HashMap<>();
        map.put(PENDING_SUBMISSION, Set.of(SUBMITTED));
        map.put(SUBMITTED, Set.of(VERIFIED, REJECTED));
        map.put(REJECTED, Set.of(SUBMITTED));
        map.put(VERIFIED, Set.of());
        ALLOWED_TRANSITIONS = Collections.unmodifiableMap(map);
    }

    private OnboardingStatus() {
    }

    public static boolean isValid(String status) {
        return VALID_STATUSES.contains(status);
    }

    public static boolean canMove(String fromStatus, String toStatus) {
        if (!isValid(toStatus)) {
            return false;
        }
        if (fromStatus == null || !isValid(fromStatus)) {
            return PENDING_SUBMISSION.equals(toStatus);
        }
        if (fromStatus.equals(toStatus)) {
            return true;
        }
        Set<String> targets = ALLOWED_TRANSITIONS.get(fromStatus);
        return targets != null && targets.contains(toStatus);
    }
}
