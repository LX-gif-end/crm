package com.crm.enums;

/**
 * @author NJ
 */

public enum BusinessStatus {
    SUCCESS(0, "成功"),
    FAIL(1, "失败");

    private final int code;
    private final String label;

    BusinessStatus(int code, String label) {
        this.code = code;
        this.label = label;
    }
    public int getCode() {
        return code;
    }

    public String getLabel() {
        return label;
    }
    public static BusinessStatus fromCode(Integer code) {
        if (code == null) return null;
        for (BusinessStatus status : values()) {
            if (status.code == code) {
                return status;
            }
        }
        return null;
    }
}
