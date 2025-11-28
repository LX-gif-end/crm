package com.crm.security.user;

import com.crm.common.exception.ServerException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

/**
 * @author crm
 */
public class SecurityUser {
    /**
     * 获取用户信息
     */
    public static ManagerDetail getManager() {
        ManagerDetail user;
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication == null || authentication.getPrincipal() == null) {
                throw new ServerException("用户未登录或登录已过期");
            }
            user = (ManagerDetail) authentication.getPrincipal();
        } catch (Exception e) {
            throw new ServerException("获取用户信息失败: " + e.getMessage());
        }

        return user;
    }

    /**
     * 获取用户ID
     */
    public static Integer getManagerId() {
        return getManager().getId();
    }

    /**
     * 获取用户所属部门ID
     */
    public static Integer getManagerDeptId() {
        ManagerDetail manager = getManager();
        if (manager.getDepartId() == null) {
            throw new ServerException("用户部门信息不存在");
        }
        return manager.getDepartId();
    }

    /**
     * 获取用户所属部门名称
     */
    public static String getManagerDeptName() {
        ManagerDetail manager = getManager();
        return manager.getDepartName(); // 可能为null，需要在前端处理
    }

    /**
     * 检查当前用户是否为管理员
     */
    public static boolean isAdmin() {
        try {
            ManagerDetail manager = getManager();
            return "admin".equals(manager.getAccount());
        } catch (Exception e) {
            return false;
        }
    }
}