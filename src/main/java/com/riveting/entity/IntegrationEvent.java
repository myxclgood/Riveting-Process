package com.riveting.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("integration_event")
@ApiModel(description = "集成事件")
public class IntegrationEvent extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "事件类型(PROCESS_CARD_PUBLISH, ITP_PLAN_PUBLISH)")
    private String eventType;

    @ApiModelProperty(value = "业务ID(工艺卡ID或ITP计划ID)")
    private Long businessId;

    @ApiModelProperty(value = "业务编号")
    private String businessCode;

    @ApiModelProperty(value = "推送数据载荷(JSON)")
    private String payload;

    @ApiModelProperty(value = "目标系统")
    private String targetSystem;

    @ApiModelProperty(value = "状态(0-待推送 1-推送中 2-推送成功 3-推送失败)")
    private Integer status;

    @ApiModelProperty(value = "重试次数")
    private Integer retryCount;

    @ApiModelProperty(value = "最大重试次数")
    private Integer maxRetry;

    @ApiModelProperty(value = "最后重试时间")
    private LocalDateTime lastRetryTime;

    @ApiModelProperty(value = "下次重试时间")
    private LocalDateTime nextRetryTime;

    @ApiModelProperty(value = "成功时间")
    private LocalDateTime successTime;

    @ApiModelProperty(value = "错误信息")
    private String errorMessage;

    @ApiModelProperty(value = "请求URL")
    private String requestUrl;

    @ApiModelProperty(value = "响应状态码")
    private Integer responseCode;

    @ApiModelProperty(value = "响应内容")
    private String responseBody;

    public enum EventType {
        PROCESS_CARD_PUBLISH,
        ITP_PLAN_PUBLISH
    }

    public enum Status {
        PENDING(0, "待推送"),
        PROCESSING(1, "推送中"),
        SUCCESS(2, "推送成功"),
        FAILED(3, "推送失败");

        private final Integer code;
        private final String desc;

        Status(Integer code, String desc) {
            this.code = code;
            this.desc = desc;
        }

        public Integer getCode() {
            return code;
        }

        public String getDesc() {
            return desc;
        }
    }
}
