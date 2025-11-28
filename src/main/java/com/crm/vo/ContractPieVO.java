package com.crm.vo;

import lombok.Data;
import java.util.List;

@Data
public class ContractPieVO {
    /**
     * 合同类型列表（如["产品合同","服务合同","框架合同"]）
     */
    private List<String> typeList;

    /**
     * 各类型合同数据（数量+金额）
     */
    private List<ContractTypeCount> pieData;

    @Data
    public static class ContractTypeCount {
        /**
         * 合同数量
         */
        private Integer count;

        /**
         * 合同金额（单位：分）
         */
        private Long amount;
    }
}