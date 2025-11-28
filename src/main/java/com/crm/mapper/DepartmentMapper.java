package com.crm.mapper;

import com.crm.entity.Department;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * <p>
 *  Mapper 接口
 * </p>
 *
 * @author crm
 * @since 2025-10-12
 */
public interface DepartmentMapper extends BaseMapper<Department> {

    @Select("SELECT * FROM t_dept WHERE parent_id = #{parentId} AND status = 1 ORDER BY sort ASC")
    List<Department> selectByParentId(Long parentId);

    @Select("SELECT * FROM t_dept WHERE status = 1 ORDER BY sort ASC")
    List<Department> selectAll();

}
