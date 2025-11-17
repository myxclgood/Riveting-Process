package com.riveting.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 工艺卡实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("process_card")
@ApiModel(description = "工艺卡")
public class ProcessCard extends BaseEntity {

    private static final long serialVersionUID = 1L;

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

    @ApiModelProperty(value = "是否锁定(0-否 1-是)")
    private Integer locked;

    @ApiModelProperty(value = "锁定人")
    private String lockBy;

    @ApiModelProperty(value = "锁定时间")
    private String lockTime;
}
