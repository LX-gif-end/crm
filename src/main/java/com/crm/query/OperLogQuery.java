package com.crm.query;

import lombok.Data;
import java.util.Date;

@Data
public class OperLogQuery {
    private Integer page = 1;
    private Integer limit = 10;

    // 操作时间段筛选
    private Date startTime;
    private Date endTime;

    // 其他筛选条件
    private String operName;
    private String title;
    private Integer businessType;
    private Integer status;
}
