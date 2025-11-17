package com.riveting.integration;

import com.riveting.integration.connector.ProductionSystemConnector;
import com.riveting.integration.dto.IntegrationResponse;
import com.riveting.integration.dto.ProcessCardPayload;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.RestTemplate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ProductionSystemConnectorTest {

    @Mock
    private RestTemplate restTemplate;

    private ProductionSystemConnector connector;
    private ProcessCardPayload testPayload;

    @BeforeEach
    public void setUp() {
        connector = new ProductionSystemConnector(restTemplate);
        ReflectionTestUtils.setField(connector, "productionSystemUrl", "http://test-server/api/production/receive");
        ReflectionTestUtils.setField(connector, "integrationEnabled", true);
        ReflectionTestUtils.setField(connector, "timeout", 5000);

        testPayload = new ProcessCardPayload();
        testPayload.setId(1L);
        testPayload.setCardCode("PC-2024-001");
        testPayload.setCardName("Test Process Card");
    }

    @Test
    public void testSendProcessCard_Success() {
        ResponseEntity<String> mockResponse = new ResponseEntity<>(
            "{\"status\":\"success\"}",
            HttpStatus.OK
        );

        when(restTemplate.exchange(
            anyString(),
            eq(HttpMethod.POST),
            any(HttpEntity.class),
            eq(String.class)
        )).thenReturn(mockResponse);

        IntegrationResponse response = connector.sendProcessCard(testPayload);

        assertTrue(response.isSuccess());
        assertEquals(200, response.getStatusCode());
        assertEquals("推送成功", response.getMessage());
        assertNotNull(response.getData());

        verify(restTemplate).exchange(
            eq("http://test-server/api/production/receive"),
            eq(HttpMethod.POST),
            any(HttpEntity.class),
            eq(String.class)
        );
    }

    @Test
    public void testSendProcessCard_HttpClientError() {
        when(restTemplate.exchange(
            anyString(),
            eq(HttpMethod.POST),
            any(HttpEntity.class),
            eq(String.class)
        )).thenThrow(new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Bad Request"));

        IntegrationResponse response = connector.sendProcessCard(testPayload);

        assertFalse(response.isSuccess());
        assertEquals(400, response.getStatusCode());
        assertTrue(response.getMessage().contains("HTTP错误"));
    }

    @Test
    public void testSendProcessCard_HttpServerError() {
        when(restTemplate.exchange(
            anyString(),
            eq(HttpMethod.POST),
            any(HttpEntity.class),
            eq(String.class)
        )).thenThrow(new HttpServerErrorException(HttpStatus.INTERNAL_SERVER_ERROR, "Internal Server Error"));

        IntegrationResponse response = connector.sendProcessCard(testPayload);

        assertFalse(response.isSuccess());
        assertEquals(500, response.getStatusCode());
        assertTrue(response.getMessage().contains("HTTP错误"));
    }

    @Test
    public void testSendProcessCard_NetworkException() {
        when(restTemplate.exchange(
            anyString(),
            eq(HttpMethod.POST),
            any(HttpEntity.class),
            eq(String.class)
        )).thenThrow(new RuntimeException("Connection timeout"));

        IntegrationResponse response = connector.sendProcessCard(testPayload);

        assertFalse(response.isSuccess());
        assertEquals(500, response.getStatusCode());
        assertTrue(response.getMessage().contains("系统异常"));
    }

    @Test
    public void testSendProcessCard_IntegrationDisabled() {
        ReflectionTestUtils.setField(connector, "integrationEnabled", false);

        IntegrationResponse response = connector.sendProcessCard(testPayload);

        assertTrue(response.isSuccess());
        assertEquals(200, response.getStatusCode());
        assertTrue(response.getMessage().contains("模拟推送成功"));

        verify(restTemplate, never()).exchange(
            anyString(),
            any(HttpMethod.class),
            any(HttpEntity.class),
            eq(String.class)
        );
    }
}
