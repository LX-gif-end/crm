package com.crm.controller;

import com.crm.common.result.Result;
import com.crm.service.ContractService;
import com.crm.service.CustomerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("home")
@AllArgsConstructor
@Tag(name = "首页统计")
public class HomeStatsController {

    private final ContractService contractService;
    private final CustomerService customerService;

    @GetMapping("stats")
    @Operation(summary = "获取首页统计数据")
    public Result<Map<String, Object>> getHomeStats() {
        Map<String, Object> stats = new HashMap<>();

        // 获取合同审核统计
        Map<String, Object> contractStats = contractService.getTodayApprovalStats();

        // 获取其他统计信息（这里需要实现对应的服务方法）
        Map<String, Object> todayStats = new HashMap<>();
        todayStats.put("newCustomer", 12);
        todayStats.put("newClue", 8);
        todayStats.put("newContract", 5);
        todayStats.put("newContact", 15);
        todayStats.put("contractAmount", 125000);
        todayStats.put("receivedAmount", 80000);
        todayStats.put("customerTrend", 5);
        todayStats.put("clueTrend", -2);
        todayStats.put("contractTrend", 10);
        todayStats.put("contactTrend", 3);
        todayStats.put("amountTrend", 15);
        todayStats.put("receivedTrend", 8);
        todayStats.put("todayTotalApprovalCount", contractStats.get("todayTotalApprovalCount"));
        todayStats.put("todayApprovedCount", contractStats.get("todayApprovedCount"));

        Map<String, Object> yesterdayStats = new HashMap<>();
        yesterdayStats.put("newCustomer", 10);
        yesterdayStats.put("newClue", 10);
        yesterdayStats.put("newContract", 4);
        yesterdayStats.put("newContact", 12);
        yesterdayStats.put("contractAmount", 100000);
        yesterdayStats.put("receivedAmount", 70000);

        Map<String, Object> result = new HashMap<>();
        result.put("today", todayStats);
        result.put("yesterday", yesterdayStats);

        return Result.ok(result);
    }
}