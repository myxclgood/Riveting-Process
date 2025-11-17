package com.riveting.controller.process;

import com.riveting.common.result.Result;
import com.riveting.entity.ProcessStep;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.web.bind.annotation.*;

/**
 * 工序管理控制器
 */
@Api(tags = "工序管理")
@RestController
@RequestMapping("/api/process/step")
public class ProcessStepController {

    @ApiOperation("创建工序")
    @PostMapping("/create")
    public Result<ProcessStep> create(@RequestBody ProcessStep processStep) {
        return Result.success("工序创建成功", processStep);
    }

    @ApiOperation("更新工序")
    @PutMapping("/update")
    public Result<ProcessStep> update(@RequestBody ProcessStep processStep) {
        return Result.success("工序更新成功", processStep);
    }

    @ApiOperation("删除工序")
    @DeleteMapping("/delete/{id}")
    public Result<Void> delete(
            @ApiParam(value = "工序ID", required = true) 
            @PathVariable Long id) {
        return Result.success("工序删除成功");
    }

    @ApiOperation("根据ID查询工序")
    @GetMapping("/get/{id}")
    public Result<ProcessStep> getById(
            @ApiParam(value = "工序ID", required = true) 
            @PathVariable Long id) {
        ProcessStep step = new ProcessStep();
        step.setId(id);
        return Result.success(step);
    }

    @ApiOperation("根据工艺卡ID查询工序列表")
    @GetMapping("/listByCardId/{cardId}")
    public Result<?> listByCardId(
            @ApiParam(value = "工艺卡ID", required = true) 
            @PathVariable Long cardId) {
        return Result.success();
    }

    @ApiOperation("调整工序顺序")
    @PostMapping("/reorder")
    public Result<Void> reorder(
            @ApiParam(value = "工序ID", required = true) @RequestParam Long stepId,
            @ApiParam(value = "新的顺序", required = true) @RequestParam Integer newOrder) {
        return Result.success("工序顺序调整成功");
    }

    @ApiOperation("复制工序")
    @PostMapping("/copy/{id}")
    public Result<ProcessStep> copy(
            @ApiParam(value = "工序ID", required = true) 
            @PathVariable Long id) {
        return Result.success("工序复制成功");
    }
}
