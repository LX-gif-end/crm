package com.crm.controller;

import com.crm.common.result.PageResult;
import com.crm.common.result.Result;
import com.crm.enums.BusinessType;
import com.crm.query.ApprovalQuery;
import com.crm.query.ContractQuery;
import com.crm.query.ContractTrendQuery;
import com.crm.query.IdQuery;
import com.crm.service.ContractService;
import com.crm.vo.ContractVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import com.crm.common.aop.Log;

import java.util.Map;

/**
 * <p>
 *  前端控制器
 * </p>
 *
 * @author crm
 * @since 2025-10-12
 */
@Slf4j
@Tag(name = "合同管理")
@RestController
@RequestMapping("contract")
@AllArgsConstructor
@CrossOrigin(origins = "http://localhost:4000", maxAge = 3600)
public class ContractController {
    private final ContractService contractService;

    @PostMapping("page")
    @Operation(summary = "合同列表——分页")
    public Result<PageResult<ContractVO>> getPage(@RequestBody @Validated ContractQuery contractQuery) {
        return Result.ok(contractService.getPage(contractQuery));
    }

    @PostMapping("saveOrUpdate")
    @Operation(summary = "新增/修改合同信息")
    public Result saveOrUpdate(@RequestBody @Validated ContractVO contractVO) {
        contractService.saveOrUpdate(contractVO);
        return Result.ok();
    }
    @PostMapping("detail")
    @Operation(summary = "获取合同详情")
    public Result<ContractVO> getDetail(@RequestBody @Validated Map<String, Integer> request) {
        Integer id = request.get("id");
        return Result.ok(contractService.getDetail(id));
    }
    @PostMapping("startApproval")
    @Operation(summary = "启动合同审批")
    @Log(title = "启动合同审批", businessType = BusinessType.INSERT_OR_UPDATE)
    public Result startApproval(@RequestBody @Validated IdQuery idQuery) {
        contractService.startApproval(idQuery);
        return Result.ok();
    }

    @PostMapping("approvalContract")
    @Operation(summary = "合同审批")
    @Log(title = "合同审批", businessType = BusinessType.INSERT_OR_UPDATE)
    public Result approvalContract(@RequestBody @Validated ApprovalQuery query) {
        contractService.approvalContract(query);
        return Result.ok();
    }

    @PostMapping("getOverview")
    @Operation(summary = "获取合同概览统计")
    public Result<Map<String, Object>> getContractOverview() {
        return Result.ok(contractService.getContractOverview());
    }

    @PostMapping("getTodayStats")
    @Operation(summary = "获取当日审核统计")
    public Result<Map<String, Object>> getTodayApprovalStats() {
        return Result.ok(contractService.getTodayApprovalStats());
    }

    @PostMapping("getTrend")
    @Operation(summary = "获取合同趋势数据")
    public Result<Map<String, Object>> getContractTrend(@RequestBody ContractTrendQuery query) {
        return Result.ok(contractService.getContractTrend(query));
    }

    @PostMapping("getPie")
    @Operation(summary = "获取合同饼图数据")
    public Result<Map<String, Object>> getContractPieData(@RequestBody ContractTrendQuery query) {
        return Result.ok(contractService.getContractPieData(query));
    }

}
