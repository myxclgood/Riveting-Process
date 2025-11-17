package com.riveting.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 工序实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("process_step")
@ApiModel(description = "工序")
public class ProcessStep extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "工艺卡ID")
    private Long cardId;

    @ApiModelProperty(value = "工序编号")
    private String stepCode;

    @ApiModelProperty(value = "工序名称")
    private String stepName;

    @ApiModelProperty(value = "工序类型")
    private String stepType;

    @ApiModelProperty(value = "工序序号")
    private Integer stepOrder;

    @ApiModelProperty(value = "工序描述")
    private String stepDescription;

    @ApiModelProperty(value = "操作要求")
    private String operationRequirement;

    @ApiModelProperty(value = "前置工序ID")
    private Long preStepId;

    @ApiModelProperty(value = "是否关键工序(0-否 1-是)")
    private Integer isKeyStep;

    @ApiModelProperty(value = "是否并行工序(0-否 1-是)")
    private Integer isParallel;

    @ApiModelProperty(value = "单件工时(分钟)")
    private BigDecimal standardTime;

    @ApiModelProperty(value = "准备时间(分钟)")
    private BigDecimal prepareTime;

    @ApiModelProperty(value = "技能要求")
    private String skillRequirement;

    @ApiModelProperty(value = "人数要求")
    private Integer personnelCount;

    @ApiModelProperty(value = "状态(0-草稿 1-生效)")
    private Integer status;
}
