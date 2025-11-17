package com.riveting.integration;

import com.alibaba.fastjson2.JSON;
import com.riveting.entity.IntegrationEvent;
import com.riveting.entity.ProcessCard;
import com.riveting.integration.connector.ProductionSystemConnector;
import com.riveting.integration.dto.IntegrationResponse;
import com.riveting.integration.dto.ProcessCardPayload;
import com.riveting.integration.service.ProductionIntegrationService;
import com.riveting.service.IntegrationEventService;
import com.riveting.service.ProcessCardService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ProductionIntegrationServiceTest {

    @Mock
    private ProcessCardService processCardService;

    @Mock
    private IntegrationEventService integrationEventService;

    @Mock
    private ProductionSystemConnector productionSystemConnector;

    @InjectMocks
    private ProductionIntegrationService productionIntegrationService;

    private ProcessCard testProcessCard;
    private IntegrationEvent testIntegrationEvent;

    @BeforeEach
    public void setUp() {
        testProcessCard = new ProcessCard();
        testProcessCard.setId(1L);
        testProcessCard.setCardCode("PC-2024-001");
        testProcessCard.setCardName("机身蒙皮铆接工艺卡");
        testProcessCard.setVersion("V1.0");
        testProcessCard.setProductModel("C919-01");
        testProcessCard.setProductName("C919客机机身蒙皮");
        testProcessCard.setStatus(3);

        testIntegrationEvent = new IntegrationEvent();
        testIntegrationEvent.setId(1L);
        testIntegrationEvent.setEventType("PROCESS_CARD_PUBLISH");
        testIntegrationEvent.setBusinessId(1L);
        testIntegrationEvent.setBusinessCode("PC-2024-001");
        testIntegrationEvent.setStatus(IntegrationEvent.Status.PENDING.getCode());
        testIntegrationEvent.setRetryCount(0);
    }

    @Test
    public void testSyncProcessCardToProduction_Success() {
        when(processCardService.getById(1L)).thenReturn(testProcessCard);
        when(integrationEventService.createEvent(anyString(), anyLong(), anyString(), anyString()))
            .thenReturn(testIntegrationEvent);
        when(productionSystemConnector.getProductionSystemUrl())
            .thenReturn("http://localhost:8080/api/production/receive");
        when(productionSystemConnector.sendProcessCard(any()))
            .thenReturn(IntegrationResponse.success(200, "Success", "{\"result\":\"ok\"}"));

        productionIntegrationService.syncProcessCardToProduction(1L);

        verify(processCardService).getById(1L);
        verify(integrationEventService).createEvent(
            eq("PROCESS_CARD_PUBLISH"),
            eq(1L),
            eq("PC-2024-001"),
            anyString()
        );
        verify(integrationEventService).updateEventProcessing(eq(1L), anyString());
        verify(productionSystemConnector).sendProcessCard(any(ProcessCardPayload.class));
        verify(integrationEventService).updateEventSuccess(eq(1L), eq(200), anyString());
    }

    @Test
    public void testSyncProcessCardToProduction_Failure() {
        when(processCardService.getById(1L)).thenReturn(testProcessCard);
        when(integrationEventService.createEvent(anyString(), anyLong(), anyString(), anyString()))
            .thenReturn(testIntegrationEvent);
        when(productionSystemConnector.getProductionSystemUrl())
            .thenReturn("http://localhost:8080/api/production/receive");
        when(productionSystemConnector.sendProcessCard(any()))
            .thenReturn(IntegrationResponse.failure(500, "Internal Server Error"));

        productionIntegrationService.syncProcessCardToProduction(1L);

        verify(integrationEventService).updateEventFailed(eq(1L), anyString(), eq(500), isNull());
    }

    @Test
    public void testSyncProcessCardToProduction_ProcessCardNotFound() {
        when(processCardService.getById(1L)).thenReturn(null);

        productionIntegrationService.syncProcessCardToProduction(1L);

        verify(processCardService).getById(1L);
        verify(integrationEventService, never()).createEvent(anyString(), anyLong(), anyString(), anyString());
    }

    @Test
    public void testResyncFailedEvent_Success() {
        testIntegrationEvent.setStatus(IntegrationEvent.Status.FAILED.getCode());
        testIntegrationEvent.setRetryCount(1);
        
        ProcessCardPayload payload = new ProcessCardPayload();
        payload.setId(1L);
        payload.setCardCode("PC-2024-001");
        payload.setCardName("机身蒙皮铆接工艺卡");
        
        testIntegrationEvent.setPayload(JSON.toJSONString(payload));

        when(integrationEventService.getById(1L)).thenReturn(testIntegrationEvent);
        when(productionSystemConnector.getProductionSystemUrl())
            .thenReturn("http://localhost:8080/api/production/receive");
        when(productionSystemConnector.sendProcessCard(any()))
            .thenReturn(IntegrationResponse.success(200, "Success", "{\"result\":\"ok\"}"));

        productionIntegrationService.resyncFailedEvent(1L);

        verify(integrationEventService).getById(1L);
        verify(integrationEventService).updateEventSuccess(eq(1L), eq(200), anyString());
    }

    @Test
    public void testResyncFailedEvent_AlreadySuccess() {
        testIntegrationEvent.setStatus(IntegrationEvent.Status.SUCCESS.getCode());

        when(integrationEventService.getById(1L)).thenReturn(testIntegrationEvent);

        productionIntegrationService.resyncFailedEvent(1L);

        verify(integrationEventService).getById(1L);
        verify(productionSystemConnector, never()).sendProcessCard(any());
    }

    @Test
    public void testPayloadStructure() {
        when(processCardService.getById(1L)).thenReturn(testProcessCard);
        when(integrationEventService.createEvent(anyString(), anyLong(), anyString(), anyString()))
            .thenReturn(testIntegrationEvent);
        when(productionSystemConnector.getProductionSystemUrl())
            .thenReturn("http://localhost:8080/api/production/receive");
        when(productionSystemConnector.sendProcessCard(any()))
            .thenReturn(IntegrationResponse.success(200, "Success", "{\"result\":\"ok\"}"));

        productionIntegrationService.syncProcessCardToProduction(1L);

        ArgumentCaptor<String> payloadCaptor = ArgumentCaptor.forClass(String.class);
        verify(integrationEventService).createEvent(
            anyString(),
            anyLong(),
            anyString(),
            payloadCaptor.capture()
        );

        String payloadJson = payloadCaptor.getValue();
        ProcessCardPayload payload = JSON.parseObject(payloadJson, ProcessCardPayload.class);

        assertNotNull(payload);
        assertEquals(1L, payload.getId());
        assertEquals("PC-2024-001", payload.getCardCode());
        assertEquals("机身蒙皮铆接工艺卡", payload.getCardName());
        assertEquals("V1.0", payload.getVersion());
        assertEquals("C919-01", payload.getProductModel());
        assertEquals("C919客机机身蒙皮", payload.getProductName());
        assertEquals(3, payload.getStatus());
        assertNotNull(payload.getPublishTime());
    }
}
