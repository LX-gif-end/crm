package com.crm.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@ApiModel("跟进记录")
public class FollowUpVO {

    @ApiModelProperty(value = "线索ID", required = true)
    @NotNull(message = "线索ID不能为空")
    private Integer leadId;

    @ApiModelProperty(value = "跟进方式", required = true)
    @NotNull(message = "跟进方式不能为空")
    private Integer followType;

    @ApiModelProperty(value = "跟进内容", required = true)
    @NotBlank(message = "跟进内容不能为空")
    private String content;

    @ApiModelProperty("下次跟进时间")
    private LocalDateTime nextFollowTime;

    @ApiModelProperty("跟进结果")
    private String result;

    @ApiModelProperty("更新线索状态")
    private Integer newFollowStatus;
}
