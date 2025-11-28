package com.crm.vo;

import lombok.Data;

import java.util.List;

/**
 * @author NJ
 */
@Data
public class ContractTrendVO {
    private List<String> timeList; // 时间列表
    private List<Integer> countList; // 合同数量列表
    private List<Long> amountList; // 合同金额列表（分）
}