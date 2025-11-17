package com.riveting.integration.connector;

import com.alibaba.fastjson2.JSON;
import com.riveting.integration.dto.IntegrationResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestTemplate;

@Slf4j
@Component
public class ProductionSystemConnector {

    @Value("${integration.production.url:http://localhost:8080/api/production/receive}")
    private String productionSystemUrl;

    @Value("${integration.production.enabled:false}")
    private Boolean integrationEnabled;

    @Value("${integration.production.timeout:5000}")
    private Integer timeout;

    private final RestTemplate restTemplate;

    public ProductionSystemConnector(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public IntegrationResponse sendProcessCard(Object payload) {
        if (!integrationEnabled) {
            log.info("集成服务已禁用，模拟推送成功: url={}", productionSystemUrl);
            return IntegrationResponse.success(200, "集成服务已禁用，模拟推送成功", JSON.toJSONString(payload));
        }

        try {
            log.info("开始推送工艺卡数据到生产系统: url={}", productionSystemUrl);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("X-Integration-Source", "RIVETING_PROCESS_SYSTEM");

            String jsonPayload = JSON.toJSONString(payload);
            HttpEntity<String> request = new HttpEntity<>(jsonPayload, headers);

            ResponseEntity<String> response = restTemplate.exchange(
                productionSystemUrl,
                HttpMethod.POST,
                request,
                String.class
            );

            log.info("推送工艺卡数据成功: statusCode={}, responseBody={}", 
                response.getStatusCodeValue(), response.getBody());

            return IntegrationResponse.success(
                response.getStatusCodeValue(),
                "推送成功",
                response.getBody()
            );

        } catch (HttpStatusCodeException e) {
            log.error("推送工艺卡数据失败，HTTP错误: statusCode={}, message={}", 
                e.getRawStatusCode(), e.getMessage());
            return IntegrationResponse.failure(
                e.getRawStatusCode(),
                "HTTP错误: " + e.getMessage()
            );
        } catch (Exception e) {
            log.error("推送工艺卡数据失败，系统异常: message={}", e.getMessage(), e);
            return IntegrationResponse.failure(
                500,
                "系统异常: " + e.getMessage()
            );
        }
    }

    public String getProductionSystemUrl() {
        return productionSystemUrl;
    }
}
