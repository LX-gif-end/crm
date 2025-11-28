package com.crm.controller;

import com.crm.common.aop.Log;
import com.crm.common.result.PageResult;
import com.crm.common.result.Result;
import com.crm.enums.BusinessType;
import com.crm.query.OperLogQuery;
import com.crm.service.OperLogService;
import com.crm.vo.OperLogVO;
import io.swagger.v3.oas.annotations.Operation;
import lombok.AllArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * <p>
 * 操作日志记录 前端控制器
 * </p>
 *
 * @author crm
 * @since 2025-10-12
 */
@RestController
@RequestMapping("operLog")
@AllArgsConstructor
public class OperLogController {
    private final OperLogService operLogService;

    @PostMapping("page")
    @Operation(summary = "操作日志分页查询")
    @Log(title = "操作日志分页查询", businessType = BusinessType.SELECT)
    public Result<PageResult<OperLogVO>> getPage(@RequestBody @Validated OperLogQuery query) {
        return Result.ok(operLogService.getPage(query));
    }

}
