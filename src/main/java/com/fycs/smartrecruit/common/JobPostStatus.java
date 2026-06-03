package com.fycs.smartrecruit.common;

import java.util.Set;

public final class JobPostStatus {

    public static final String OPEN = "OPEN";
    public static final String PAUSED = "PAUSED";
    public static final String OFFLINE = "OFFLINE";

    private static final Set<String> VALID = Set.of(OPEN, PAUSED, OFFLINE);

    private JobPostStatus() {
    }

    public static boolean isValid(String status) {
        return status != null && VALID.contains(status);
    }

    public static boolean isOpen(String status) {
        return OPEN.equals(status);
    }
}
