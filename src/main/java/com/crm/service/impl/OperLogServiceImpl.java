package com.crm.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.crm.common.result.PageResult;
import com.crm.entity.OperLog;
import com.crm.enums.BusinessStatus;
import com.crm.enums.BusinessType;
import com.crm.mapper.OperLogMapper;
import com.crm.query.OperLogQuery;
import com.crm.service.OperLogService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.crm.utils.AddressUtils;
import com.crm.vo.OperLogVO;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * <p>
 * 操作日志记录 服务实现类
 * </p>
 *
 * @author crm
 * @since 2025-10-12
 */
@Service
@AllArgsConstructor
public class OperLogServiceImpl extends ServiceImpl<OperLogMapper, OperLog> implements OperLogService {
    private final OperLogMapper operLogMapper;
    @Override
    public void recordOperLog(OperLog operLog) {
        operLog.setOperLocation(AddressUtils.getRealAddressByIP(operLog.getOperIp()));
        operLog.setOperTime(LocalDateTime.now());
        baseMapper.insert(operLog);
    }

    @Override
    public PageResult<OperLogVO> getPage(OperLogQuery query) {
        LambdaQueryWrapper<OperLog> wrapper = new LambdaQueryWrapper<>();

        // 操作时间段筛选
        if (query.getStartTime() != null) {
            wrapper.ge(OperLog::getOperTime, query.getStartTime());
        }
        if (query.getEndTime() != null) {
            wrapper.le(OperLog::getOperTime, query.getEndTime());
        }

        // 其他筛选条件
        if (StringUtils.hasText(query.getOperName())) {
            wrapper.like(OperLog::getOperName, query.getOperName());
        }
        if (StringUtils.hasText(query.getTitle())) {
            wrapper.like(OperLog::getTitle, query.getTitle());
        }
        if (query.getBusinessType() != null) {
            wrapper.eq(OperLog::getOperType, query.getBusinessType());
        }
        if (query.getStatus() != null) {
            wrapper.eq(OperLog::getStatus, query.getStatus());
        }

        // 按操作时间倒序排列
        wrapper.orderByDesc(OperLog::getOperTime);

        Page<OperLog> page = new Page<>(query.getPage(), query.getLimit());
        Page<OperLog> result = operLogMapper.selectPage(page, wrapper);

        // 转换为VO
        List<OperLogVO> voList = result.getRecords().stream().map(this::convertToVO).collect(Collectors.toList());

        return new PageResult<>(voList, result.getTotal());
    }

    private OperLogVO convertToVO(OperLog operLog) {
        OperLogVO vo = new OperLogVO();
        vo.setId(operLog.getId().longValue());
        vo.setTitle(operLog.getTitle());
        vo.setBusinessType(operLog.getOperType());
        vo.setBusinessTypeName(getBusinessTypeName(operLog.getOperType()));
        vo.setMethod(operLog.getMethod());
        vo.setRequestMethod(operLog.getRequestMethod());
        vo.setOperName(operLog.getOperName());
        vo.setManagerId(operLog.getManagerId());
        vo.setOperUrl(operLog.getOperUrl());
        vo.setOperIp(operLog.getOperIp());
        vo.setOperParam(operLog.getOperParam());
        vo.setJsonResult(operLog.getJsonResult());
        vo.setStatus(operLog.getStatus());
        vo.setStatusName(getStatusName(operLog.getStatus()));
        vo.setErrorMsg(operLog.getErrorMsg());
        vo.setCostTime(operLog.getCostTime());
        vo.setOperTime(java.util.Date.from(operLog.getOperTime().atZone(java.time.ZoneId.systemDefault()).toInstant()));
        return vo;
    }

    private String getBusinessTypeName(Integer businessType) {
        if (businessType == null) return "";
        try {
            BusinessType[] types = BusinessType.values();
            if (businessType >= 0 && businessType < types.length) {
                return types[businessType].getLabel();
            }
        } catch (Exception e) {
            log.error("转换业务类型失败:"+ e.getMessage(), e);
        }
        return "";
    }

    private String getStatusName(Integer status) {
        if (status == null) return "";
        try {
            BusinessStatus businessStatus = BusinessStatus.fromCode(status);
            if (businessStatus != null) {
                return businessStatus.getLabel();
            }
        } catch (Exception e) {
            log.error("转换状态失败: " + e.getMessage(), e);
        }
        return "";
    }
}
