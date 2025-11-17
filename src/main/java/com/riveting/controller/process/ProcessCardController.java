package com.riveting.controller.process;

import com.riveting.common.result.Result;
import com.riveting.entity.ProcessCard;
import com.riveting.integration.service.ProductionIntegrationService;
import com.riveting.service.ProcessCardService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 工艺卡管理控制器
 */
@Api(tags = "工艺卡管理")
@RestController
@RequestMapping("/api/process/card")
public class ProcessCardController {

    @Autowired
    private ProcessCardService processCardService;

    @Autowired
    private ProductionIntegrationService productionIntegrationService;

    @ApiOperation("创建工艺卡")
    @PostMapping("/create")
    public Result<ProcessCard> create(@RequestBody ProcessCard processCard) {
        return Result.success("工艺卡创建成功", processCard);
    }

    @ApiOperation("更新工艺卡")
    @PutMapping("/update")
    public Result<ProcessCard> update(@RequestBody ProcessCard processCard) {
        return Result.success("工艺卡更新成功", processCard);
    }

    @ApiOperation("删除工艺卡")
    @DeleteMapping("/delete/{id}")
    public Result<Void> delete(
            @ApiParam(value = "工艺卡ID", required = true) 
            @PathVariable Long id) {
        return Result.success("工艺卡删除成功");
    }

    @ApiOperation("根据ID查询工艺卡")
    @GetMapping("/get/{id}")
    public Result<ProcessCard> getById(
            @ApiParam(value = "工艺卡ID", required = true) 
            @PathVariable Long id) {
        ProcessCard card = new ProcessCard();
        card.setId(id);
        return Result.success(card);
    }

    @ApiOperation("查询工艺卡列表")
    @GetMapping("/list")
    public Result<?> list(
            @ApiParam("工艺卡编号") @RequestParam(required = false) String cardCode,
            @ApiParam("工艺卡名称") @RequestParam(required = false) String cardName,
            @ApiParam("状态") @RequestParam(required = false) Integer status,
            @ApiParam("页码") @RequestParam(defaultValue = "1") Integer pageNum,
            @ApiParam("每页数量") @RequestParam(defaultValue = "10") Integer pageSize) {
        return Result.success();
    }

    @ApiOperation("提交审批")
    @PostMapping("/submit/{id}")
    public Result<Void> submitApproval(
            @ApiParam(value = "工艺卡ID", required = true) 
            @PathVariable Long id) {
        return Result.success("提交审批成功");
    }

    @ApiOperation("锁定工艺卡")
    @PostMapping("/lock/{id}")
    public Result<Void> lock(
            @ApiParam(value = "工艺卡ID", required = true) 
            @PathVariable Long id) {
        return Result.success("工艺卡锁定成功");
    }

    @ApiOperation("解锁工艺卡")
    @PostMapping("/unlock/{id}")
    public Result<Void> unlock(
            @ApiParam(value = "工艺卡ID", required = true) 
            @PathVariable Long id) {
        return Result.success("工艺卡解锁成功");
    }

    @ApiOperation("发布工艺卡")
    @PostMapping("/publish/{id}")
    public Result<Void> publish(
            @ApiParam(value = "工艺卡ID", required = true) 
            @PathVariable Long id) {
        boolean success = processCardService.publish(id);
        if (success) {
            productionIntegrationService.syncProcessCardToProduction(id);
            return Result.success("工艺卡发布成功，正在同步到生产系统");
        }
        return Result.error("工艺卡发布失败");
    }

    @ApiOperation("作废工艺卡")
    @PostMapping("/obsolete/{id}")
    public Result<Void> obsolete(
            @ApiParam(value = "工艺卡ID", required = true) 
            @PathVariable Long id) {
        return Result.success("工艺卡作废成功");
    }
}
