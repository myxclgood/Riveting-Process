package com.riveting.controller.itp;

import com.riveting.common.result.Result;
import com.riveting.entity.ItpPlan;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.web.bind.annotation.*;

/**
 * ITP质量计划管理控制器
 */
@Api(tags = "ITP质量计划管理")
@RestController
@RequestMapping("/api/itp/plan")
public class ItpPlanController {

    @ApiOperation("创建ITP计划")
    @PostMapping("/create")
    public Result<ItpPlan> create(@RequestBody ItpPlan itpPlan) {
        return Result.success("ITP计划创建成功", itpPlan);
    }

    @ApiOperation("更新ITP计划")
    @PutMapping("/update")
    public Result<ItpPlan> update(@RequestBody ItpPlan itpPlan) {
        return Result.success("ITP计划更新成功", itpPlan);
    }

    @ApiOperation("删除ITP计划")
    @DeleteMapping("/delete/{id}")
    public Result<Void> delete(
            @ApiParam(value = "ITP计划ID", required = true) 
            @PathVariable Long id) {
        return Result.success("ITP计划删除成功");
    }

    @ApiOperation("根据ID查询ITP计划")
    @GetMapping("/get/{id}")
    public Result<ItpPlan> getById(
            @ApiParam(value = "ITP计划ID", required = true) 
            @PathVariable Long id) {
        ItpPlan plan = new ItpPlan();
        plan.setId(id);
        return Result.success(plan);
    }

    @ApiOperation("查询ITP计划列表")
    @GetMapping("/list")
    public Result<?> list(
            @ApiParam("ITP编号") @RequestParam(required = false) String itpCode,
            @ApiParam("ITP名称") @RequestParam(required = false) String itpName,
            @ApiParam("状态") @RequestParam(required = false) Integer status,
            @ApiParam("页码") @RequestParam(defaultValue = "1") Integer pageNum,
            @ApiParam("每页数量") @RequestParam(defaultValue = "10") Integer pageSize) {
        return Result.success();
    }

    @ApiOperation("根据工艺卡ID查询ITP计划")
    @GetMapping("/getByCardId/{cardId}")
    public Result<ItpPlan> getByCardId(
            @ApiParam(value = "工艺卡ID", required = true) 
            @PathVariable Long cardId) {
        return Result.success();
    }

    @ApiOperation("提交审批")
    @PostMapping("/submit/{id}")
    public Result<Void> submitApproval(
            @ApiParam(value = "ITP计划ID", required = true) 
            @PathVariable Long id) {
        return Result.success("提交审批成功");
    }

    @ApiOperation("发布ITP计划")
    @PostMapping("/publish/{id}")
    public Result<Void> publish(
            @ApiParam(value = "ITP计划ID", required = true) 
            @PathVariable Long id) {
        return Result.success("ITP计划发布成功");
    }

    @ApiOperation("导出ITP计划")
    @GetMapping("/export/{id}")
    public Result<Void> export(
            @ApiParam(value = "ITP计划ID", required = true) 
            @PathVariable Long id) {
        return Result.success("ITP计划导出成功");
    }
}
