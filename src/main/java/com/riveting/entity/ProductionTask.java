package com.riveting.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Date;

/**
 * 生产任务实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("production_task")
@ApiModel(description = "生产任务")
public class ProductionTask extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "任务编号")
    private String taskCode;

    @ApiModelProperty(value = "任务名称")
    private String taskName;

    @ApiModelProperty(value = "关联工艺卡ID")
    private Long cardId;

    @ApiModelProperty(value = "关联工艺卡编号")
    private String cardCode;

    @ApiModelProperty(value = "关联ITP计划ID")
    private Long itpId;

    @ApiModelProperty(value = "关联ITP计划编号")
    private String itpCode;

    @ApiModelProperty(value = "产品型号")
    private String productModel;

    @ApiModelProperty(value = "产品名称")
    private String productName;

    @ApiModelProperty(value = "生产数量")
    private Integer quantity;

    @ApiModelProperty(value = "已完成数量")
    private Integer completedQuantity;

    @ApiModelProperty(value = "合格数量")
    private Integer qualifiedQuantity;

    @ApiModelProperty(value = "不合格数量")
    private Integer unqualifiedQuantity;

    @ApiModelProperty(value = "计划开始时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date planStartTime;

    @ApiModelProperty(value = "计划完成时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date planEndTime;

    @ApiModelProperty(value = "实际开始时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date actualStartTime;

    @ApiModelProperty(value = "实际完成时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date actualEndTime;

    @ApiModelProperty(value = "分配车间")
    private String workshop;

    @ApiModelProperty(value = "分配班组")
    private String team;

    @ApiModelProperty(value = "负责人")
    private String leader;

    @ApiModelProperty(value = "状态(0-未开始 1-进行中 2-已暂停 3-已完成 4-已取消)")
    private Integer status;

    @ApiModelProperty(value = "优先级(1-低 2-中 3-高)")
    private Integer priority;

    @ApiModelProperty(value = "完成进度(%)")
    private Integer progress;
}
