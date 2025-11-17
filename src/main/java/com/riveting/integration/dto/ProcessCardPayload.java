package com.riveting.integration.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

@Data
@ApiModel(description = "工艺卡推送载荷")
public class ProcessCardPayload implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "工艺卡ID")
    private Long id;

    @ApiModelProperty(value = "工艺卡编号")
    private String cardCode;

    @ApiModelProperty(value = "工艺卡名称")
    private String cardName;

    @ApiModelProperty(value = "版本号")
    private String version;

    @ApiModelProperty(value = "产品型号")
    private String productModel;

    @ApiModelProperty(value = "产品名称")
    private String productName;

    @ApiModelProperty(value = "适用范围")
    private String applicableScope;

    @ApiModelProperty(value = "适用车间")
    private String applicableWorkshop;

    @ApiModelProperty(value = "工艺类型(1-铆接 2-焊接 3-装配)")
    private Integer processType;

    @ApiModelProperty(value = "状态(0-草稿 1-待审核 2-已审核 3-已发布 4-已作废)")
    private Integer status;

    @ApiModelProperty(value = "编制人")
    private String compiler;

    @ApiModelProperty(value = "编制日期")
    private String compileDate;

    @ApiModelProperty(value = "审核人")
    private String reviewer;

    @ApiModelProperty(value = "审核日期")
    private String reviewDate;

    @ApiModelProperty(value = "批准人")
    private String approver;

    @ApiModelProperty(value = "批准日期")
    private String approveDate;

    @ApiModelProperty(value = "发布时间")
    private String publishTime;
}
