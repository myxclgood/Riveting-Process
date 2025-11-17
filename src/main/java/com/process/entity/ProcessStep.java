package com.process.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("process_step")
public class ProcessStep {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long processCardId;

    private String name;

    private String description;

    private Integer stepOrder;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;

    @TableLogic
    private Integer deleted;
}
