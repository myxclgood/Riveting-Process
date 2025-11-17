package com.riveting.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 检验点实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("inspection_point")
@ApiModel(description = "检验点")
public class InspectionPoint extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "ITP计划ID")
    private Long itpId;

    @ApiModelProperty(value = "关联工序ID")
    private Long stepId;

    @ApiModelProperty(value = "检验点编号")
    private String pointCode;

    @ApiModelProperty(value = "检验点名称")
    private String pointName;

    @ApiModelProperty(value = "检验阶段(H-停工待检 W-见证点 R-常规检验)")
    private String inspectionStage;

    @ApiModelProperty(value = "检验时机(1-工序前 2-工序中 3-工序后)")
    private Integer inspectionTiming;

    @ApiModelProperty(value = "检验类型(1-首件检验 2-过程检验 3-末件检验)")
    private Integer inspectionType;

    @ApiModelProperty(value = "检验频次")
    private String inspectionFrequency;

    @ApiModelProperty(value = "检验方法")
    private String inspectionMethod;

    @ApiModelProperty(value = "检验要求")
    private String inspectionRequirement;

    @ApiModelProperty(value = "操作者自检(0-否 1-是)")
    private Integer selfInspection;

    @ApiModelProperty(value = "检验员专检(0-否 1-是)")
    private Integer inspectorCheck;

    @ApiModelProperty(value = "质量工程师检验(0-否 1-是)")
    private Integer qeCheck;

    @ApiModelProperty(value = "客户见证(0-否 1-是)")
    private Integer customerWitness;

    @ApiModelProperty(value = "检验点序号")
    private Integer pointOrder;

    @ApiModelProperty(value = "状态(0-草稿 1-生效)")
    private Integer status;
}
