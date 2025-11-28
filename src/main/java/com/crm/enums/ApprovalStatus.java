package com.crm.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ApprovalStatus {
    INITIAL(0, "初始化"),
    APPROVED(1, "同意"),
    REJECTED(2, "拒绝");

    private final int value;
    private final String description;
}