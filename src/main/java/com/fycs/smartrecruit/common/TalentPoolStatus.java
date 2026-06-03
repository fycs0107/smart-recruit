package com.fycs.smartrecruit.common;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

public final class TalentPoolStatus {

    public static final String ACTIVE = "ACTIVE";
    public static final String COMMUNICATING = "COMMUNICATING";
    public static final String RESERVE = "RESERVE";
    public static final String BLACKLISTED = "BLACKLISTED";

    private static final Set<String> VALID_STATUSES = Set.of(ACTIVE, COMMUNICATING, RESERVE, BLACKLISTED);
    private static final Map<String, Set<String>> ALLOWED_TRANSITIONS;

    static {
        Map<String, Set<String>> map = new HashMap<>();
        map.put(ACTIVE, Set.of(COMMUNICATING, RESERVE, BLACKLISTED));
        map.put(COMMUNICATING, Set.of(ACTIVE, RESERVE, BLACKLISTED));
        map.put(RESERVE, Set.of(ACTIVE, COMMUNICATING, BLACKLISTED));
        map.put(BLACKLISTED, Set.of(RESERVE, ACTIVE));
        ALLOWED_TRANSITIONS = Collections.unmodifiableMap(map);
    }

    private TalentPoolStatus() {
    }

    public static boolean isValid(String status) {
        return VALID_STATUSES.contains(status);
    }

    public static boolean canMove(String fromStatus, String toStatus) {
        if (!isValid(toStatus)) {
            return false;
        }
        if (fromStatus == null || !isValid(fromStatus)) {
            return ACTIVE.equals(toStatus);
        }
        if (fromStatus.equals(toStatus)) {
            return true;
        }
        Set<String> targets = ALLOWED_TRANSITIONS.get(fromStatus);
        return targets != null && targets.contains(toStatus);
    }
}
