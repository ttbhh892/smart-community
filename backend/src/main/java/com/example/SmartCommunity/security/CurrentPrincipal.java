package com.example.SmartCommunity.security;

import cn.dev33.satoken.stp.StpUtil;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

@Component
public class CurrentPrincipal {

    public static final String RESIDENT_PREFIX = "resident:";
    public static final String ADMIN_PREFIX = "admin:";
    public static final String STAFF_PREFIX = "staff:";

    public Long requireResidentID() {
        return requireID(RESIDENT_PREFIX, "该操作仅限居民账号");
    }

    public Long requireAdminID() {
        return requireID(ADMIN_PREFIX, "该操作仅限管理员账号");
    }

    public Long requireStaffID() {
        return requireID(STAFF_PREFIX, "该操作仅限工作人员账号");
    }

    public boolean isResident() {
        return loginID().startsWith(RESIDENT_PREFIX);
    }

    public boolean isAdmin() {
        return loginID().startsWith(ADMIN_PREFIX);
    }

    public Long currentResidentIDOrNull() {
        return isResident() ? parseID(loginID(), RESIDENT_PREFIX) : null;
    }

    public Long currentAdminIDOrNull() {
        return isAdmin() ? parseID(loginID(), ADMIN_PREFIX) : null;
    }

    private Long requireID(String prefix, String message) {
        String loginID = loginID();
        if (!loginID.startsWith(prefix)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, message);
        }
        return parseID(loginID, prefix);
    }

    private String loginID() {
        if (!StpUtil.isLogin()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "登录已失效，请重新登录");
        }
        return StpUtil.getLoginIdAsString();
    }

    private Long parseID(String loginID, String prefix) {
        try {
            return Long.valueOf(loginID.substring(prefix.length()));
        } catch (RuntimeException exception) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "登录身份格式无效，请重新登录");
        }
    }
}
