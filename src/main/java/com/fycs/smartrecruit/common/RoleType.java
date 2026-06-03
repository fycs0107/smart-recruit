package com.fycs.smartrecruit.common;

public final class RoleType {

    public static final int ADMIN = 1;
    public static final int HR = 2;
    public static final int CANDIDATE = 3;
    public static final int LEGACY_CANDIDATE = 5;

    private RoleType() {
    }

    public static boolean isHrOrAdmin(Integer roleType) {
        return roleType != null && (roleType == ADMIN || roleType == HR);
    }

    public static boolean isAdmin(Integer roleType) {
        return roleType != null && roleType == ADMIN;
    }

    public static boolean isCandidate(Integer roleType) {
        return roleType != null && (roleType == CANDIDATE || roleType == LEGACY_CANDIDATE);
    }
}
