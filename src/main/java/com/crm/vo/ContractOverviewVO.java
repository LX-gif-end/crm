package com.crm.vo;

import lombok.Data;

@Data
public class ContractOverviewVO {
    private Integer totalCount; // 总合同数
    private Integer totalTrend; // 总合同数环比（%）
    private Integer validCount; // 已生效合同数
    private Integer validTrend; // 已生效合同数环比（%）
    private Long totalAmount; // 合同总金额（分）
    private Integer amountTrend; // 金额环比（%）
}