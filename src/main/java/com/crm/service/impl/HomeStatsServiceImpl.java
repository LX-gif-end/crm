package com.crm.service.impl;

import com.crm.dto.HomeStatsDTO;
import com.crm.mapper.ContractMapper;
import com.crm.mapper.CustomerMapper;

import com.crm.mapper.LeadMapper;
import com.crm.mapper.ManagerMapper;
import com.crm.service.HomeStatsService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Service
@AllArgsConstructor
public class HomeStatsServiceImpl implements HomeStatsService {

    private final CustomerMapper customerMapper;
    private final LeadMapper leadMapper;
    private final ContractMapper contractMapper;
    private final ManagerMapper managerMapper;

    @Override
    public HomeStatsDTO getHomeStats() {
        HomeStatsDTO result = new HomeStatsDTO();
        LocalDate today = LocalDate.now();
        LocalDate yesterday = today.minusDays(1);

        // 今日时间范围（00:00:00 - 23:59:59）
        LocalDateTime todayStart = today.atStartOfDay();
        LocalDateTime todayEnd = today.atTime(23, 59, 59);
        // 昨日时间范围
        LocalDateTime yesterdayStart = yesterday.atStartOfDay();
        LocalDateTime yesterdayEnd = yesterday.atTime(23, 59, 59);

        // 今日数据统计
        HomeStatsDTO.TodayStats todayStats = new HomeStatsDTO.TodayStats();
        todayStats.setNewCustomer(customerMapper.countByCreateTime(todayStart, todayEnd));
        todayStats.setNewClue(leadMapper.countByCreateTime(todayStart, todayEnd));
        todayStats.setNewContract(contractMapper.countByCreateTime(todayStart, todayEnd));
        todayStats.setNewContact(managerMapper.countByCreateTime(todayStart, todayEnd));
        todayStats.setContractAmount(contractMapper.sumAmountByCreateTime(todayStart, todayEnd));
        todayStats.setReceivedAmount(contractMapper.sumReceivedAmountByCreateTime(todayStart, todayEnd));

        // 昨日数据统计
        HomeStatsDTO.YesterdayStats yesterdayStats = new HomeStatsDTO.YesterdayStats();
        yesterdayStats.setNewCustomer(customerMapper.countByCreateTime(yesterdayStart, yesterdayEnd));
        yesterdayStats.setNewClue(leadMapper.countByCreateTime(yesterdayStart, yesterdayEnd));
        yesterdayStats.setNewContract(contractMapper.countByCreateTime(yesterdayStart, yesterdayEnd));
        yesterdayStats.setNewContact(managerMapper.countByCreateTime(yesterdayStart, yesterdayEnd));
        yesterdayStats.setContractAmount(contractMapper.sumAmountByCreateTime(yesterdayStart, yesterdayEnd));
        yesterdayStats.setReceivedAmount(contractMapper.sumReceivedAmountByCreateTime(yesterdayStart, yesterdayEnd));

        // 计算环比（四舍五入取整）
        todayStats.setCustomerTrend(calcTrend(todayStats.getNewCustomer(), yesterdayStats.getNewCustomer()));
        todayStats.setClueTrend(calcTrend(todayStats.getNewClue(), yesterdayStats.getNewClue()));
        todayStats.setContractTrend(calcTrend(todayStats.getNewContract(), yesterdayStats.getNewContract()));
        todayStats.setContactTrend(calcTrend(todayStats.getNewContact(), yesterdayStats.getNewContact()));
        todayStats.setAmountTrend(calcTrend(todayStats.getContractAmount(), yesterdayStats.getContractAmount()));
        todayStats.setReceivedTrend(calcTrend(todayStats.getReceivedAmount(), yesterdayStats.getReceivedAmount()));

        // 组装结果
        result.setToday(todayStats);
        result.setYesterday(yesterdayStats);
        return result;
    }

    /**
     * 计算环比增长率：(今日数/昨日数 - 1) * 100
     */
    private Integer calcTrend(Number todayNum, Number yesterdayNum) {
        if (yesterdayNum.longValue() == 0) {
            return todayNum.longValue() > 0 ? 100 : 0;
        }
        double trend = (todayNum.doubleValue() / yesterdayNum.doubleValue() - 1) * 100;
        return (int) Math.round(trend);
    }
}