package com.process.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("process_dependency")
public class ProcessDependency {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long stepId;

    private Long predecessorStepId;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableLogic
    private Integer deleted;
}
