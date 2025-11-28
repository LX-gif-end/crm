package com.crm.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * @author crm
 */
@Data
@AllArgsConstructor
@NoArgsConstructor  // 添加无参构造函数
@Schema(description = "用户登录")
public class SysTokenVO implements Serializable {
    private static final long serialVersionUID = 1L;

    @Schema(description = "access_token")
    private String access_token;

    // 新增部门信息字段
    private Long deptId;
    private String deptName;
    private List<Long> deptIds;

    // 添加一个只包含access_token的构造函数
    public SysTokenVO(String access_token) {
        this.access_token = access_token;
    }
}