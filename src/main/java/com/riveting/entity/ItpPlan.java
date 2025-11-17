package com.riveting.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * ITP质量计划实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("itp_plan")
@ApiModel(description = "ITP质量计划")
public class ItpPlan extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "ITP编号")
    private String itpCode;

    @ApiModelProperty(value = "ITP名称")
    private String itpName;

    @ApiModelProperty(value = "版本号")
    private String version;

    @ApiModelProperty(value = "关联工艺卡ID")
    private Long cardId;

    @ApiModelProperty(value = "关联工艺卡编号")
    private String cardCode;

    @ApiModelProperty(value = "产品型号")
    private String productModel;

    @ApiModelProperty(value = "产品名称")
    private String productName;

    @ApiModelProperty(value = "适用范围")
    private String applicableScope;

    @ApiModelProperty(value = "质量标准")
    private String qualityStandard;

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
