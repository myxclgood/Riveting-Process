package com.example.searchapi.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("itp_plan")
public class ItpPlan {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private String planName;
    private String description;
    private String status;
    private String version;
    private String owner;
    private LocalDateTime createdDate;
    private LocalDateTime updatedDate;
    private LocalDateTime inspectionDate;
    private String testType;
    
    @TableLogic
    private Integer deleted;
}
