package com.fycs.smartrecruit.common;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

public final class HcRequestStatus {

    public static final String DRAFT = "DRAFT";
    public static final String PENDING_MANAGER = "PENDING_MANAGER";
    public static final String PENDING_HRBP = "PENDING_HRBP";
    public static final String APPROVED = "APPROVED";
    public static final String REJECTED = "REJECTED";
    public static final String CANCELLED = "CANCELLED";

    private static final Set<String> VALID_STATUSES = Set.of(
            DRAFT, PENDING_MANAGER, PENDING_HRBP, APPROVED, REJECTED, CANCELLED
    );

    private static final Map<String, Set<String>> ALLOWED_TRANSITIONS;

    static {
        Map<String, Set<String>> map = new HashMap<>();
        map.put(DRAFT, Set.of(PENDING_MANAGER, CANCELLED));
        map.put(PENDING_MANAGER, Set.of(PENDING_HRBP, REJECTED, CANCELLED));
        map.put(PENDING_HRBP, Set.of(APPROVED, REJECTED, CANCELLED));
        map.put(APPROVED, Set.of());
        map.put(REJECTED, Set.of());
        map.put(CANCELLED, Set.of());
        ALLOWED_TRANSITIONS = Collections.unmodifiableMap(map);
    }

    private HcRequestStatus() {
    }

    public static boolean isValid(String status) {
        return VALID_STATUSES.contains(status);
    }

    public static boolean canMove(String fromStatus, String toStatus) {
        if (!isValid(toStatus)) {
            return false;
        }
        if (fromStatus == null || !isValid(fromStatus)) {
            return DRAFT.equals(toStatus);
        }
        if (fromStatus.equals(toStatus)) {
            return true;
        }
        Set<String> targets = ALLOWED_TRANSITIONS.get(fromStatus);
        return targets != null && targets.contains(toStatus);
    }
}
