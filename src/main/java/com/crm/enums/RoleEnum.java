package com.crm.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 角色枚举类（管理角色ID）
 */
@Getter
@AllArgsConstructor
public enum RoleEnum {
    ADMIN(1, "管理员"),  // 管理员角色ID
    SALES(2, "销售");    // 销售角色ID

    private final Integer roleId;
    private final String roleName;
}