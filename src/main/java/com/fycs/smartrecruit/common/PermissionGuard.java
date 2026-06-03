package com.fycs.smartrecruit.common;

import com.fycs.smartrecruit.entity.SysUser;
import com.fycs.smartrecruit.mapper.SysUserMapper;

public final class PermissionGuard {

    private PermissionGuard() {
    }

    public static void requireHrOrAdmin(Long currentUserId, SysUserMapper sysUserMapper) {
        if (!isHrOrAdmin(currentUserId, sysUserMapper)) {
            throw new BizException(ApiErrorCode.FORBIDDEN, "Permission denied: HR or Admin role required.");
        }
    }

    public static void requireAdmin(Long currentUserId, SysUserMapper sysUserMapper) {
        if (!isAdmin(currentUserId, sysUserMapper)) {
            throw new BizException(ApiErrorCode.FORBIDDEN, "Permission denied: Admin role required.");
        }
    }

    public static boolean isHrOrAdmin(Long currentUserId, SysUserMapper sysUserMapper) {
        SysUser user = sysUserMapper.selectById(currentUserId);
        return user != null && RoleType.isHrOrAdmin(user.getRoleType());
    }

    public static boolean isAdmin(Long currentUserId, SysUserMapper sysUserMapper) {
        SysUser user = sysUserMapper.selectById(currentUserId);
        return user != null && RoleType.isAdmin(user.getRoleType());
    }
}
