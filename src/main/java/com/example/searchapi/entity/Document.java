package com.example.searchapi.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("document")
public class Document {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private String title;
    private String content;
    private String documentType;
    private String status;
    private String version;
    private String owner;
    private LocalDateTime createdDate;
    private LocalDateTime updatedDate;
    private String filePath;
    
    @TableLogic
    private Integer deleted;
}
