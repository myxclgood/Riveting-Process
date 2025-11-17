package com.example.searchapi.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("process_card")
public class ProcessCard {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private String name;
    private String description;
    private String status;
    private String version;
    private String owner;
    private LocalDateTime createdDate;
    private LocalDateTime updatedDate;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private String approvalState;
    
    @TableLogic
    private Integer deleted;
}
