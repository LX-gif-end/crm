package com.crm.mapper;

import com.crm.entity.Customer;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.crm.query.CustomerTrendQuery;
import com.crm.vo.CustomerTrendVO;
import com.github.yulichang.base.MPJBaseMapper;
import io.lettuce.core.dynamic.annotation.Param;

import java.time.LocalDateTime;
import java.util.List;

/**
 * <p>
 *  Mapper 接口
 * </p>
 *
 * @author crm
 * @since 2025-10-12
 */
public interface CustomerMapper extends MPJBaseMapper<Customer> {
    List<CustomerTrendVO> getTradeStatistics(@Param("query") CustomerTrendQuery query);

    List<CustomerTrendVO> getTradeStatisticsByDay(@Param("query") CustomerTrendQuery query);

    List<CustomerTrendVO> getTradeStatisticsByWeek(@Param("query") CustomerTrendQuery query);

    // 新增：按创建时间统计客户数量
    Integer countByCreateTime(@Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime);

}
