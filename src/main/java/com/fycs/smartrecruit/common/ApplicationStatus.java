package com.fycs.smartrecruit.common;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

public final class ApplicationStatus {

    public static final String APPLIED = "APPLIED";
    public static final String SCREENING = "SCREENING";
    public static final String INTERVIEW = "INTERVIEW";
    public static final String OFFERED = "OFFERED";
    public static final String REJECTED = "REJECTED";

    private static final Set<String> VALID_STATUSES = Set.of(APPLIED, SCREENING, INTERVIEW, OFFERED, REJECTED);
    private static final Map<String, Set<String>> ALLOWED_TRANSITIONS;

    static {
        Map<String, Set<String>> map = new HashMap<>();
        map.put(APPLIED, Set.of(SCREENING, REJECTED));
        map.put(SCREENING, Set.of(INTERVIEW, REJECTED));
        map.put(INTERVIEW, Set.of(OFFERED, REJECTED));
        map.put(OFFERED, Set.of());
        map.put(REJECTED, Set.of());
        ALLOWED_TRANSITIONS = Collections.unmodifiableMap(map);
    }

    private ApplicationStatus() {
    }

    public static boolean isValid(String status) {
        return VALID_STATUSES.contains(status);
    }

    public static boolean canMove(String fromStatus, String toStatus) {
        if (!isValid(toStatus)) {
            return false;
        }
        if (fromStatus == null || !isValid(fromStatus)) {
            return APPLIED.equals(toStatus);
        }
        if (fromStatus.equals(toStatus)) {
            return true;
        }
        Set<String> targets = ALLOWED_TRANSITIONS.get(fromStatus);
        return targets != null && targets.contains(toStatus);
    }
}
