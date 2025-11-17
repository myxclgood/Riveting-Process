package com.riveting.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.riveting.entity.IntegrationEvent;
import com.riveting.mapper.IntegrationEventMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
public class IntegrationEventService extends ServiceImpl<IntegrationEventMapper, IntegrationEvent> {

    public IntegrationEvent createEvent(String eventType, Long businessId, String businessCode, String payload) {
        IntegrationEvent event = new IntegrationEvent();
        event.setEventType(eventType);
        event.setBusinessId(businessId);
        event.setBusinessCode(businessCode);
        event.setPayload(payload);
        event.setTargetSystem("PRODUCTION_SYSTEM");
        event.setStatus(IntegrationEvent.Status.PENDING.getCode());
        event.setRetryCount(0);
        event.setMaxRetry(3);
        this.save(event);
        log.info("创建集成事件: eventType={}, businessId={}, eventId={}", eventType, businessId, event.getId());
        return event;
    }

    public void updateEventSuccess(Long eventId, Integer responseCode, String responseBody) {
        IntegrationEvent event = this.getById(eventId);
        if (event != null) {
            event.setStatus(IntegrationEvent.Status.SUCCESS.getCode());
            event.setSuccessTime(LocalDateTime.now());
            event.setResponseCode(responseCode);
            event.setResponseBody(responseBody);
            this.updateById(event);
            log.info("更新集成事件为成功: eventId={}", eventId);
        }
    }

    public void updateEventFailed(Long eventId, String errorMessage, Integer responseCode, String responseBody) {
        IntegrationEvent event = this.getById(eventId);
        if (event != null) {
            event.setStatus(IntegrationEvent.Status.FAILED.getCode());
            event.setErrorMessage(errorMessage);
            event.setResponseCode(responseCode);
            event.setResponseBody(responseBody);
            event.setRetryCount(event.getRetryCount() + 1);
            event.setLastRetryTime(LocalDateTime.now());
            
            if (event.getRetryCount() < event.getMaxRetry()) {
                long delayMinutes = calculateBackoffDelay(event.getRetryCount());
                event.setNextRetryTime(LocalDateTime.now().plusMinutes(delayMinutes));
                event.setStatus(IntegrationEvent.Status.PENDING.getCode());
                log.info("更新集成事件为待重试: eventId={}, retryCount={}, nextRetryTime={}", 
                    eventId, event.getRetryCount(), event.getNextRetryTime());
            } else {
                log.error("集成事件推送失败，已达最大重试次数: eventId={}", eventId);
            }
            
            this.updateById(event);
        }
    }

    public void updateEventProcessing(Long eventId, String requestUrl) {
        IntegrationEvent event = this.getById(eventId);
        if (event != null) {
            event.setStatus(IntegrationEvent.Status.PROCESSING.getCode());
            event.setRequestUrl(requestUrl);
            event.setLastRetryTime(LocalDateTime.now());
            this.updateById(event);
            log.info("更新集成事件为推送中: eventId={}", eventId);
        }
    }

    public List<IntegrationEvent> getFailedEvents() {
        return this.list(new LambdaQueryWrapper<IntegrationEvent>()
            .eq(IntegrationEvent::getStatus, IntegrationEvent.Status.FAILED.getCode())
            .eq(IntegrationEvent::getDeleted, 0));
    }

    public List<IntegrationEvent> getPendingRetryEvents() {
        return this.list(new LambdaQueryWrapper<IntegrationEvent>()
            .eq(IntegrationEvent::getStatus, IntegrationEvent.Status.PENDING.getCode())
            .le(IntegrationEvent::getNextRetryTime, LocalDateTime.now())
            .gt(IntegrationEvent::getRetryCount, 0)
            .eq(IntegrationEvent::getDeleted, 0));
    }

    private long calculateBackoffDelay(int retryCount) {
        return (long) Math.pow(2, retryCount);
    }
}
