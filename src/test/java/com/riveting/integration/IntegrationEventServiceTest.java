package com.riveting.integration;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.riveting.entity.IntegrationEvent;
import com.riveting.mapper.IntegrationEventMapper;
import com.riveting.service.IntegrationEventService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class IntegrationEventServiceTest {

    @Mock
    private IntegrationEventMapper integrationEventMapper;

    @InjectMocks
    private IntegrationEventService integrationEventService;

    @BeforeEach
    public void setUp() {
    }

    @Test
    public void testCreateEvent() {
        when(integrationEventMapper.insert(any(IntegrationEvent.class))).thenReturn(1);

        IntegrationEvent event = integrationEventService.createEvent(
            "PROCESS_CARD_PUBLISH",
            1L,
            "PC-2024-001",
            "{\"id\":1}"
        );

        assertNotNull(event);
        assertEquals("PROCESS_CARD_PUBLISH", event.getEventType());
        assertEquals(1L, event.getBusinessId());
        assertEquals("PC-2024-001", event.getBusinessCode());
        assertEquals("{\"id\":1}", event.getPayload());
        assertEquals("PRODUCTION_SYSTEM", event.getTargetSystem());
        assertEquals(IntegrationEvent.Status.PENDING.getCode(), event.getStatus());
        assertEquals(0, event.getRetryCount());
        assertEquals(3, event.getMaxRetry());

        verify(integrationEventMapper).insert(any(IntegrationEvent.class));
    }

    @Test
    public void testUpdateEventSuccess() {
        IntegrationEvent event = new IntegrationEvent();
        event.setId(1L);
        event.setStatus(IntegrationEvent.Status.PROCESSING.getCode());

        when(integrationEventMapper.selectById(1L)).thenReturn(event);
        when(integrationEventMapper.updateById(any(IntegrationEvent.class))).thenReturn(1);

        integrationEventService.updateEventSuccess(1L, 200, "{\"result\":\"ok\"}");

        ArgumentCaptor<IntegrationEvent> eventCaptor = ArgumentCaptor.forClass(IntegrationEvent.class);
        verify(integrationEventMapper).updateById(eventCaptor.capture());

        IntegrationEvent updatedEvent = eventCaptor.getValue();
        assertEquals(IntegrationEvent.Status.SUCCESS.getCode(), updatedEvent.getStatus());
        assertEquals(200, updatedEvent.getResponseCode());
        assertEquals("{\"result\":\"ok\"}", updatedEvent.getResponseBody());
        assertNotNull(updatedEvent.getSuccessTime());
    }

    @Test
    public void testUpdateEventFailed_WithRetry() {
        IntegrationEvent event = new IntegrationEvent();
        event.setId(1L);
        event.setStatus(IntegrationEvent.Status.PROCESSING.getCode());
        event.setRetryCount(1);
        event.setMaxRetry(3);

        when(integrationEventMapper.selectById(1L)).thenReturn(event);
        when(integrationEventMapper.updateById(any(IntegrationEvent.class))).thenReturn(1);

        integrationEventService.updateEventFailed(1L, "Connection timeout", 500, null);

        ArgumentCaptor<IntegrationEvent> eventCaptor = ArgumentCaptor.forClass(IntegrationEvent.class);
        verify(integrationEventMapper).updateById(eventCaptor.capture());

        IntegrationEvent updatedEvent = eventCaptor.getValue();
        assertEquals(IntegrationEvent.Status.PENDING.getCode(), updatedEvent.getStatus());
        assertEquals(2, updatedEvent.getRetryCount());
        assertEquals("Connection timeout", updatedEvent.getErrorMessage());
        assertNotNull(updatedEvent.getLastRetryTime());
        assertNotNull(updatedEvent.getNextRetryTime());
    }

    @Test
    public void testUpdateEventFailed_MaxRetriesReached() {
        IntegrationEvent event = new IntegrationEvent();
        event.setId(1L);
        event.setStatus(IntegrationEvent.Status.PROCESSING.getCode());
        event.setRetryCount(2);
        event.setMaxRetry(3);

        when(integrationEventMapper.selectById(1L)).thenReturn(event);
        when(integrationEventMapper.updateById(any(IntegrationEvent.class))).thenReturn(1);

        integrationEventService.updateEventFailed(1L, "Connection timeout", 500, null);

        ArgumentCaptor<IntegrationEvent> eventCaptor = ArgumentCaptor.forClass(IntegrationEvent.class);
        verify(integrationEventMapper).updateById(eventCaptor.capture());

        IntegrationEvent updatedEvent = eventCaptor.getValue();
        assertEquals(IntegrationEvent.Status.FAILED.getCode(), updatedEvent.getStatus());
        assertEquals(3, updatedEvent.getRetryCount());
    }

    @Test
    public void testGetFailedEvents() {
        IntegrationEvent failedEvent1 = new IntegrationEvent();
        failedEvent1.setId(1L);
        failedEvent1.setStatus(IntegrationEvent.Status.FAILED.getCode());

        IntegrationEvent failedEvent2 = new IntegrationEvent();
        failedEvent2.setId(2L);
        failedEvent2.setStatus(IntegrationEvent.Status.FAILED.getCode());

        when(integrationEventMapper.selectList(any(LambdaQueryWrapper.class)))
            .thenReturn(Arrays.asList(failedEvent1, failedEvent2));

        List<IntegrationEvent> failedEvents = integrationEventService.getFailedEvents();

        assertNotNull(failedEvents);
        assertEquals(2, failedEvents.size());
        verify(integrationEventMapper).selectList(any(LambdaQueryWrapper.class));
    }

    @Test
    public void testGetPendingRetryEvents() {
        IntegrationEvent pendingEvent = new IntegrationEvent();
        pendingEvent.setId(1L);
        pendingEvent.setStatus(IntegrationEvent.Status.PENDING.getCode());
        pendingEvent.setRetryCount(1);
        pendingEvent.setNextRetryTime(LocalDateTime.now().minusMinutes(5));

        when(integrationEventMapper.selectList(any(LambdaQueryWrapper.class)))
            .thenReturn(Arrays.asList(pendingEvent));

        List<IntegrationEvent> pendingEvents = integrationEventService.getPendingRetryEvents();

        assertNotNull(pendingEvents);
        assertEquals(1, pendingEvents.size());
        verify(integrationEventMapper).selectList(any(LambdaQueryWrapper.class));
    }
}
