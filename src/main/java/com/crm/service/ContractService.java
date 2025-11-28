package com.crm.service;

import com.crm.common.result.PageResult;
import com.crm.entity.Contract;
import com.baomidou.mybatisplus.extension.service.IService;
import com.crm.query.ApprovalQuery;
import com.crm.query.ContractQuery;
import com.crm.query.ContractTrendQuery;
import com.crm.query.IdQuery;
import com.crm.vo.ContractVO;

import java.util.Map;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author crm
 * @since 2025-10-12
 */
public interface ContractService extends IService<Contract> {

    /**
     * 获取合同列表
     * @param query
     * @return
     */
    PageResult<ContractVO> getPage(ContractQuery query);

    /**
     * 保存或更新合同
     * @param contractVO
     */
    void saveOrUpdate(ContractVO contractVO);
    /**
     * 获取合同详情
     * @param id
     * @return
     */
    ContractVO getDetail(Integer id);

    /**
     * 开启合同审批
     * @param query
     */
    void startApproval(IdQuery query);

    /**
     * 审批合同
     * @param query
     */
    void approvalContract(ApprovalQuery query);


    Map<String, Object> getTodayApprovalStats();
    Map<String, Object> getContractOverview();
    Map<String, Object> getContractTrend(ContractTrendQuery query);
    Map<String, Object> getContractPieData(ContractTrendQuery query);
}
