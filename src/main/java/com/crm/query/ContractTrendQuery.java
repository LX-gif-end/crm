package com.crm.query;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.time.LocalDateTime;


/**
     * 合同趋势统计查询参数
     * @author NJ
     */
    @Data
    public class ContractTrendQuery {
        /**
         * 统计类型：day/week/monthrange/daterange
         */
//        @NotBlank(message = "统计类型不能为空")
//        private String transactionType;

        /**
         * 时间范围：[开始时间, 结束时间]（yyyy-MM-dd HH:mm:ss）
         */
        //private String[] timeRange;

        private String queryType;
        private LocalDateTime startTime;
        private LocalDateTime endTime;
        private String groupBy;
        private Integer managerId;
    }
