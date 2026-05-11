package com.ai.copywriting.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("generation_record")
public class GenerationRecord {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private Long templateId;
    private Integer generationType;
    private String toolType;
    private String inputContent;
    private String outputContent;
    private Integer wordCount;
    private String style;
    private Integer costTokens;
    private Integer costTime;
    private Integer isFavorite;
    private Integer status;
    private String errorMsg;
    @TableLogic
    private Integer deleted;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
