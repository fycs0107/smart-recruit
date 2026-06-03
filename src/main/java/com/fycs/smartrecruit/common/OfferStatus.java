package com.fycs.smartrecruit.common;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

public final class OfferStatus {

    public static final String DRAFT = "DRAFT";
    public static final String PENDING_APPROVAL = "PENDING_APPROVAL";
    public static final String APPROVED = "APPROVED";
    public static final String REJECTED = "REJECTED";
    public static final String CANDIDATE_PENDING = "CANDIDATE_PENDING";
    public static final String CANDIDATE_ACCEPTED = "CANDIDATE_ACCEPTED";
    public static final String CANDIDATE_DECLINED = "CANDIDATE_DECLINED";
    public static final String CANCELLED = "CANCELLED";

    private static final Set<String> VALID_STATUSES = Set.of(
            DRAFT,
            PENDING_APPROVAL,
            APPROVED,
            REJECTED,
            CANDIDATE_PENDING,
            CANDIDATE_ACCEPTED,
            CANDIDATE_DECLINED,
            CANCELLED
    );

    private static final Map<String, Set<String>> ALLOWED_TRANSITIONS;

    static {
        Map<String, Set<String>> map = new HashMap<>();
        map.put(DRAFT, Set.of(PENDING_APPROVAL, CANCELLED));
        map.put(PENDING_APPROVAL, Set.of(APPROVED, REJECTED));
        map.put(APPROVED, Set.of(CANDIDATE_PENDING, CANCELLED));
        map.put(REJECTED, Set.of());
        map.put(CANDIDATE_PENDING, Set.of(CANDIDATE_ACCEPTED, CANDIDATE_DECLINED));
        map.put(CANDIDATE_ACCEPTED, Set.of());
        map.put(CANDIDATE_DECLINED, Set.of());
        map.put(CANCELLED, Set.of());
        ALLOWED_TRANSITIONS = Collections.unmodifiableMap(map);
    }

    private OfferStatus() {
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
