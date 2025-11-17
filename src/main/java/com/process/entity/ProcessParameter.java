package com.process.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("process_parameter")
public class ProcessParameter {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long stepId;

    private String name;

    private String parameterType;

    private String defaultValue;

    private Boolean required;

    private String description;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;

    @TableLogic
    private Integer deleted;
}
