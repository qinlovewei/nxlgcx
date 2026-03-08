package com.nxlgcx.common.enums;

public enum RoleCode {
    STUDENT,
    TEACHER,
    ADMIN;

    public static String normalize(String role) {
        return role == null ? null : role.toUpperCase();
    }
}
