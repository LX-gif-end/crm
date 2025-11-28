package com.crm.query;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ApprovalQuery {
    @NotNull(message = "id不能为空")
    private Integer id;
    @NotNull(message = "type不能为空")
    private  Integer type;
    @NotBlank(message = "审核内容不能为空")
    private String comment;
}
