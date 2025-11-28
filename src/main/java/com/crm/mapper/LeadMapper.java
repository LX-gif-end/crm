package com.crm.mapper;

import com.crm.entity.Lead;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;

/**
 * <p>
 *  Mapper 接口
 * </p>
 *
 * @author crm
 * @since 2025-10-12
 */
public interface LeadMapper extends BaseMapper<Lead> {

    // 新增：按创建时间统计线索数量（对应原Clue功能）
    Integer countByCreateTime(@Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime);
}
