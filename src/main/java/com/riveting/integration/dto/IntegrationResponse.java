package com.riveting.integration.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class IntegrationResponse implements Serializable {

    private static final long serialVersionUID = 1L;

    private boolean success;
    private Integer statusCode;
    private String message;
    private String data;

    public static IntegrationResponse success(Integer statusCode, String message, String data) {
        return new IntegrationResponse(true, statusCode, message, data);
    }

    public static IntegrationResponse failure(Integer statusCode, String message) {
        return new IntegrationResponse(false, statusCode, message, null);
    }
}
