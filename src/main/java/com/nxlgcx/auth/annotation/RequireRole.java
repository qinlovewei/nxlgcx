package com.nxlgcx.auth.annotation;

import com.nxlgcx.common.enums.RoleCode;

import java.lang.annotation.*;

@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RequireRole {
    RoleCode[] value();
}
