package com.crm.mapper;

import com.crm.entity.Contract;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.crm.query.ContractTrendQuery;
import com.crm.vo.ContractTrendVO;
import com.github.yulichang.base.MPJBaseMapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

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
public interface ContractMapper extends MPJBaseMapper<Contract> {
    // 按创建时间统计合同数量
    Integer countByCreateTime(@Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime);

    // 按创建时间统计合同总金额
    Long sumAmountByCreateTime(@Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime);

    // 按创建时间统计回款总金额
    Long sumReceivedAmountByCreateTime(@Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime);

}
