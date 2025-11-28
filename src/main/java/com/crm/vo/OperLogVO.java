package com.crm.vo;

import lombok.Data;
import java.util.Date;

@Data
public class OperLogVO {
    private Long id;
    private String title;
    private Integer businessType;
    private String businessTypeName;
    private String method;
    private String requestMethod;
    private String operName;
    private String managerId;
    private String operUrl;
    private String operIp;
    private String operParam;
    private String jsonResult;
    private Integer status;
    private String statusName;
    private String errorMsg;
    private Long costTime;
    private Date operTime;
}
