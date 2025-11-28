package com.crm.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class HomeSummaryVO {
    // 今日数据
    private Integer todayCustomerCount;    // 今日新增客户
    private Integer todayLeadCount;        // 今日新增线索
    private Integer todayContractCount;    // 今日新增合同
    private Integer todayFollowCount;      // 今日跟进数量

    // 本周数据
    private Integer weekCustomerCount;     // 本周新增客户
    private Integer weekContractAmount;    // 本周合同金额

    // 本月数据
    private Integer monthCustomerCount;    // 本月新增客户
    private Integer monthContractCount;    // 本月合同数量

    // 统计数据
    private Integer totalCustomerCount;    // 总客户数
    private Integer totalContractCount;    // 总合同数
    private BigDecimal totalContractAmount; // 总合同金额

    // 环比增长
    private Double customerGrowthRate;     // 客户增长率
    private Double contractGrowthRate;     // 合同增长率
}