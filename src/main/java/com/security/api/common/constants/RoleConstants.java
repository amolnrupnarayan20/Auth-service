package com.security.api.common.constants;

import java.nio.file.AccessDeniedException;

public final class RoleConstants {

    public static final String SUPER_ADMIN = "SUPER_ADMIN";
    public static final String ADMIN = "ADMIN";

    private RoleConstants() {
        // Prevent instantiation
    }

    public static boolean isPrivilegedRole(String role) {
        return RoleConstants.SUPER_ADMIN.equals(role) || RoleConstants.ADMIN.equals(role);
    }

    public static boolean isSuperAdmin(String role) {
        return RoleConstants.SUPER_ADMIN.equals(role);
    }

    public static boolean isAdmin(String role) {
        return RoleConstants.ADMIN.equals(role);
    }

    public static void denyAccess() throws AccessDeniedException {
        throw new AccessDeniedException("You are not authorized to access this resource.");
    }
}
