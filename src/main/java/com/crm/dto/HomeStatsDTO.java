package com.crm.dto;

import lombok.Data;

/**
 * 首页统计DTO
 */
@Data
public class HomeStatsDTO {
    // 今日统计数据
    private TodayStats today;
    // 昨日统计数据
    private YesterdayStats yesterday;

    @Data
    public static class TodayStats {
        private Integer newCustomer;    // 新增客户数
        private Integer newClue;        // 新增线索数
        private Integer newContract;    // 新增合同数
        private Integer newContact;     // 新增联系人数
        private Long contractAmount;    // 合同金额（分）
        private Long receivedAmount;    // 回款金额（分）
        private Integer customerTrend;  // 客户数环比（%）
        private Integer clueTrend;      // 线索数环比（%）
        private Integer contractTrend;  // 合同数环比（%）
        private Integer contactTrend;   // 联系人环比（%）
        private Integer amountTrend;    // 金额环比（%）
        private Integer receivedTrend;  // 回款环比（%）
    }

    @Data
    public static class YesterdayStats {
        private Integer newCustomer;
        private Integer newClue;
        private Integer newContract;
        private Integer newContact;
        private Long contractAmount;
        private Long receivedAmount;
    }
}