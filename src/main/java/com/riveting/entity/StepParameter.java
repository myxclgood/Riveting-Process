package com.riveting.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 工序参数实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("step_parameter")
@ApiModel(description = "工序参数")
public class StepParameter extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "工序ID")
    private Long stepId;

    @ApiModelProperty(value = "参数类型(1-铆接参数 2-工艺参数 3-质量要求)")
    private Integer paramType;

    @ApiModelProperty(value = "参数名称")
    private String paramName;

    @ApiModelProperty(value = "参数编码")
    private String paramCode;

    @ApiModelProperty(value = "参数值")
    private String paramValue;

    @ApiModelProperty(value = "参数单位")
    private String paramUnit;

    @ApiModelProperty(value = "标准值")
    private String standardValue;

    @ApiModelProperty(value = "上限值")
    private String upperLimit;

    @ApiModelProperty(value = "下限值")
    private String lowerLimit;

    @ApiModelProperty(value = "是否必填(0-否 1-是)")
    private Integer required;

    @ApiModelProperty(value = "参数说明")
    private String paramDescription;
}
