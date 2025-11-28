package com.crm.controller;

import com.crm.common.result.PageResult;
import com.crm.common.result.Result;
import com.crm.entity.FollowUp;
import com.crm.entity.Lead;
import com.crm.query.IdQuery;
import com.crm.service.LeadService;
import com.crm.query.LeadQuery;
import io.swagger.annotations.Api;
import io.swagger.v3.oas.annotations.Operation;
import lombok.AllArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * <p>
 *  前端控制器
 * </p>..
 *
 * @author crm
 * @since 2025-10-12
 */
@RestController
@RequestMapping("lead")
@Api(tags = "线索管理")
@AllArgsConstructor
public class LeadController {
    private final LeadService leadService;

    @PostMapping("page")
    @Operation(summary = "线索列表-分页")
    public Result<PageResult<Lead>> getPage(@RequestBody @Validated LeadQuery query) {
        return Result.ok(leadService.getPage(query));
    }
    @PostMapping("saveOrEdit")
    @Operation(summary = "新增/修改线索信息")
    public Result saveOrEdit(@RequestBody @Validated Lead lead) {
        leadService.saveOrEdit(lead);
        return Result.ok();
    }

    @PostMapping("followLead")
    @Operation(summary="跟进线索")
    public Result followLead(@RequestBody @Validated FollowUp followUp){
        leadService.followLead(followUp);
        return Result.ok();
    }
    @PostMapping("convertToCustomer")
    @Operation(summary = "转换线索为客户")
    public Result convertToCustomer(@RequestBody @Validated IdQuery idQuery) {
        leadService.convertToCustomer(idQuery);
        return Result.ok();
    }
}
