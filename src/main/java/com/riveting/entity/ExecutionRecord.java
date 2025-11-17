package com.riveting.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Date;

/**
 * 执行记录实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("execution_record")
@ApiModel(description = "执行记录")
public class ExecutionRecord extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "生产任务ID")
    private Long taskId;

    @ApiModelProperty(value = "工序ID")
    private Long stepId;

    @ApiModelProperty(value = "工序编号")
    private String stepCode;

    @ApiModelProperty(value = "工序名称")
    private String stepName;

    @ApiModelProperty(value = "执行人")
    private String executor;

    @ApiModelProperty(value = "执行人员ID")
    private Long executorId;

    @ApiModelProperty(value = "开始时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date startTime;

    @ApiModelProperty(value = "结束时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date endTime;

    @ApiModelProperty(value = "实际用时(分钟)")
    private Integer actualTime;

    @ApiModelProperty(value = "使用设备")
    private String equipment;

    @ApiModelProperty(value = "使用工具")
    private String tools;

    @ApiModelProperty(value = "工艺参数记录(JSON)")
    private String parameterData;

    @ApiModelProperty(value = "执行数量")
    private Integer quantity;

    @ApiModelProperty(value = "合格数量")
    private Integer qualifiedQuantity;

    @ApiModelProperty(value = "不合格数量")
    private Integer unqualifiedQuantity;

    @ApiModelProperty(value = "执行结果(1-合格 2-不合格)")
    private Integer result;

    @ApiModelProperty(value = "异常情况")
    private String abnormalSituation;

    @ApiModelProperty(value = "状态(1-进行中 2-已完成)")
    private Integer status;
}
