package com.riveting.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 检验项目实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("inspection_item")
@ApiModel(description = "检验项目")
public class InspectionItem extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "检验点ID")
    private Long pointId;

    @ApiModelProperty(value = "检验项目编号")
    private String itemCode;

    @ApiModelProperty(value = "检验项目名称")
    private String itemName;

    @ApiModelProperty(value = "检验内容")
    private String itemContent;

    @ApiModelProperty(value = "检验方法")
    private String inspectionMethod;

    @ApiModelProperty(value = "检验标准")
    private String inspectionStandard;

    @ApiModelProperty(value = "技术要求")
    private String technicalRequirement;

    @ApiModelProperty(value = "合格标准")
    private String acceptanceCriteria;

    @ApiModelProperty(value = "不合格判定")
    private String rejectionCriteria;

    @ApiModelProperty(value = "检验设备")
    private String inspectionEquipment;

    @ApiModelProperty(value = "抽样方案")
    private String samplingPlan;

    @ApiModelProperty(value = "项目序号")
    private Integer itemOrder;

    @ApiModelProperty(value = "是否关键项(0-否 1-是)")
    private Integer isKeyItem;

    @ApiModelProperty(value = "状态(0-草稿 1-生效)")
    private Integer status;
}
