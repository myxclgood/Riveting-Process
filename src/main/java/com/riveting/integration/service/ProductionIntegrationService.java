package com.riveting.integration.service;

import com.alibaba.fastjson2.JSON;
import com.riveting.entity.IntegrationEvent;
import com.riveting.entity.ProcessCard;
import com.riveting.integration.connector.ProductionSystemConnector;
import com.riveting.integration.dto.IntegrationResponse;
import com.riveting.integration.dto.ProcessCardPayload;
import com.riveting.service.IntegrationEventService;
import com.riveting.service.ProcessCardService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Slf4j
@Service
public class ProductionIntegrationService {

    private final ProcessCardService processCardService;
    private final IntegrationEventService integrationEventService;
    private final ProductionSystemConnector productionSystemConnector;

    public ProductionIntegrationService(
            ProcessCardService processCardService,
            IntegrationEventService integrationEventService,
            ProductionSystemConnector productionSystemConnector) {
        this.processCardService = processCardService;
        this.integrationEventService = integrationEventService;
        this.productionSystemConnector = productionSystemConnector;
    }

    @Async
    @Transactional(rollbackFor = Exception.class)
    public void syncProcessCardToProduction(Long processCardId) {
        log.info("开始同步工艺卡到生产系统: processCardId={}", processCardId);

        ProcessCard processCard = processCardService.getById(processCardId);
        if (processCard == null) {
            log.error("工艺卡不存在: processCardId={}", processCardId);
            return;
        }

        ProcessCardPayload payload = buildProcessCardPayload(processCard);
        String payloadJson = JSON.toJSONString(payload);

        IntegrationEvent event = integrationEventService.createEvent(
            IntegrationEvent.EventType.PROCESS_CARD_PUBLISH.name(),
            processCardId,
            processCard.getCardCode(),
            payloadJson
        );

        executeSync(event, payload);
    }

    @Transactional(rollbackFor = Exception.class)
    public void resyncFailedEvent(Long eventId) {
        log.info("开始重新同步失败事件: eventId={}", eventId);

        IntegrationEvent event = integrationEventService.getById(eventId);
        if (event == null) {
            log.error("集成事件不存在: eventId={}", eventId);
            return;
        }

        if (event.getStatus().equals(IntegrationEvent.Status.SUCCESS.getCode())) {
            log.warn("集成事件已经成功，无需重新同步: eventId={}", eventId);
            return;
        }

        ProcessCardPayload payload = JSON.parseObject(event.getPayload(), ProcessCardPayload.class);
        executeSync(event, payload);
    }

    private void executeSync(IntegrationEvent event, ProcessCardPayload payload) {
        try {
            integrationEventService.updateEventProcessing(
                event.getId(),
                productionSystemConnector.getProductionSystemUrl()
            );

            IntegrationResponse response = productionSystemConnector.sendProcessCard(payload);

            if (response.isSuccess()) {
                integrationEventService.updateEventSuccess(
                    event.getId(),
                    response.getStatusCode(),
                    response.getData()
                );
                log.info("工艺卡同步成功: eventId={}, processCardId={}", 
                    event.getId(), payload.getId());
            } else {
                integrationEventService.updateEventFailed(
                    event.getId(),
                    response.getMessage(),
                    response.getStatusCode(),
                    response.getData()
                );
                log.error("工艺卡同步失败: eventId={}, processCardId={}, errorMessage={}", 
                    event.getId(), payload.getId(), response.getMessage());
            }

        } catch (Exception e) {
            log.error("工艺卡同步异常: eventId={}, processCardId={}, error={}", 
                event.getId(), payload.getId(), e.getMessage(), e);
            integrationEventService.updateEventFailed(
                event.getId(),
                "系统异常: " + e.getMessage(),
                500,
                null
            );
        }
    }

    private ProcessCardPayload buildProcessCardPayload(ProcessCard processCard) {
        ProcessCardPayload payload = new ProcessCardPayload();
        BeanUtils.copyProperties(processCard, payload);
        payload.setPublishTime(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        return payload;
    }
}
