package com.riveting.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Date;

/**
 * 检验记录实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("inspection_record")
@ApiModel(description = "检验记录")
public class InspectionRecord extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "生产任务ID")
    private Long taskId;

    @ApiModelProperty(value = "执行记录ID")
    private Long executionId;

    @ApiModelProperty(value = "检验点ID")
    private Long pointId;

    @ApiModelProperty(value = "检验项目ID")
    private Long itemId;

    @ApiModelProperty(value = "检验点编号")
    private String pointCode;

    @ApiModelProperty(value = "检验项目编号")
    private String itemCode;

    @ApiModelProperty(value = "检验人")
    private String inspector;

    @ApiModelProperty(value = "检验人员ID")
    private Long inspectorId;

    @ApiModelProperty(value = "检验时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date inspectionTime;

    @ApiModelProperty(value = "检验数量")
    private Integer inspectionQuantity;

    @ApiModelProperty(value = "合格数量")
    private Integer qualifiedQuantity;

    @ApiModelProperty(value = "不合格数量")
    private Integer unqualifiedQuantity;

    @ApiModelProperty(value = "检验数据(JSON)")
    private String inspectionData;

    @ApiModelProperty(value = "检验结果(1-合格 2-不合格 3-让步接收)")
    private Integer result;

    @ApiModelProperty(value = "不合格描述")
    private String defectDescription;

    @ApiModelProperty(value = "处理方式(1-返工 2-返修 3-让步接收 4-报废)")
    private Integer handleMethod;

    @ApiModelProperty(value = "处理说明")
    private String handleDescription;

    @ApiModelProperty(value = "检验设备")
    private String inspectionEquipment;

    @ApiModelProperty(value = "见证人")
    private String witness;

    @ApiModelProperty(value = "审核人")
    private String reviewer;

    @ApiModelProperty(value = "审核时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date reviewTime;

    @ApiModelProperty(value = "状态(1-待检验 2-已检验 3-已审核)")
    private Integer status;
}
