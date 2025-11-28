package com.crm.mapper;

import com.crm.entity.Manager;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;

/**
 * <p>
 * 用户管理 Mapper 接口
 * </p>
 *
 * @author crm
 * @since 2025-10-12
 */
public interface ManagerMapper extends BaseMapper<Manager> {
    // 新增：按创建时间统计联系人/管理人员数量（对应原Contact功能）
    Integer countByCreateTime(@Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime);

}
