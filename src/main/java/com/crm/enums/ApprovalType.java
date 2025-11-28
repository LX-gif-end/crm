package com.crm.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ApprovalType {
    CONTRACT(0, "合同审核"),
    PAYMENT(1, "回款审核");

    private final int value;
    private final String description;
}