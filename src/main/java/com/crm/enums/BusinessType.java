package com.crm.enums;

public enum BusinessType {
    /**
     * 其它
     */
    OTHER("其它"),

    /**
     * 查询列表
     */
    SELECT("查询列表"),

    /**
     * 新增或修改
     */
    INSERT_OR_UPDATE("新增或修改"),

    /**
     * 删除
     */
    DELETE("删除"),

    /**
     * 授权
     */
    GRANT("授权"),

    /**
     * 导出
     */
    EXPORT("导出"),

    /**
     * 导入
     */
    IMPORT("导入"),

    /**
     * 强退
     */
    FORCE("强退"),

    /**
     * 清空数据
     */
    CLEAN("清空数据");

    private final String label;

    BusinessType(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
