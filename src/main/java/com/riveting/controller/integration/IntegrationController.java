package com.riveting.controller.integration;

import com.riveting.common.result.Result;
import com.riveting.entity.IntegrationEvent;
import com.riveting.integration.service.ProductionIntegrationService;
import com.riveting.service.IntegrationEventService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Api(tags = "生产系统集成管理")
@RestController
@RequestMapping("/api/integration")
public class IntegrationController {

    @Autowired
    private IntegrationEventService integrationEventService;

    @Autowired
    private ProductionIntegrationService productionIntegrationService;

    @ApiOperation("查询集成事件列表")
    @GetMapping("/events")
    public Result<List<IntegrationEvent>> listEvents(
            @ApiParam("事件类型") @RequestParam(required = false) String eventType,
            @ApiParam("状态") @RequestParam(required = false) Integer status) {
        List<IntegrationEvent> events = integrationEventService.list();
        return Result.success(events);
    }

    @ApiOperation("查询失败的集成事件")
    @GetMapping("/events/failed")
    public Result<List<IntegrationEvent>> listFailedEvents() {
        List<IntegrationEvent> events = integrationEventService.getFailedEvents();
        return Result.success(events);
    }

    @ApiOperation("手动重新同步失败的集成事件")
    @PostMapping("/events/resync/{eventId}")
    public Result<Void> resyncEvent(
            @ApiParam(value = "集成事件ID", required = true)
            @PathVariable Long eventId) {
        productionIntegrationService.resyncFailedEvent(eventId);
        return Result.success("重新同步任务已提交");
    }

    @ApiOperation("批量重新同步所有失败的集成事件")
    @PostMapping("/events/resync-all")
    public Result<Void> resyncAllFailedEvents() {
        List<IntegrationEvent> failedEvents = integrationEventService.getFailedEvents();
        for (IntegrationEvent event : failedEvents) {
            productionIntegrationService.resyncFailedEvent(event.getId());
        }
        return Result.success("批量重新同步任务已提交，共" + failedEvents.size() + "个事件");
    }

    @ApiOperation("根据ID查询集成事件详情")
    @GetMapping("/events/{eventId}")
    public Result<IntegrationEvent> getEventById(
            @ApiParam(value = "集成事件ID", required = true)
            @PathVariable Long eventId) {
        IntegrationEvent event = integrationEventService.getById(eventId);
        if (event == null) {
            return Result.error("集成事件不存在");
        }
        return Result.success(event);
    }
}
