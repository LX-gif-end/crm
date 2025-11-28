package com.crm.convert;

import com.crm.entity.SysManager;
import com.crm.security.user.ManagerDetail;
import com.crm.vo.SysManagerVO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

import java.util.List;


@Mapper
public interface SysManagerConvert {
    SysManagerConvert INSTANCE = Mappers.getMapper(SysManagerConvert.class);

    SysManager convert(SysManagerVO vo);

    /**
     * 转换用户详情，包含部门信息
     */
    @Mapping(target = "departId", source = "departId")
    @Mapping(target = "departName", ignore = true) // 部门名称需要额外查询，这里先忽略
    @Mapping(target = "authoritySet", ignore = true) // 权限集合在后续设置
    @Mapping(target = "accountNonExpired", ignore = true)
    @Mapping(target = "accountNonLocked", ignore = true)
    @Mapping(target = "credentialsNonExpired", ignore = true)
    @Mapping(target = "enabled", ignore = true)
    ManagerDetail convertDetail(SysManager entity);

    List<SysManagerVO> convertList(List<SysManager> list);
}
