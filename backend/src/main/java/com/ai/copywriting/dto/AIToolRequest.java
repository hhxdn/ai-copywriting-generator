package com.ai.copywriting.dto;

import lombok.Data;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
public class AIToolRequest {
    @NotBlank(message = "工具类型不能为空")
    private String toolType;
    @NotBlank(message = "输入内容不能为空")
    private String inputContent;
    private Integer targetWordCount;
    private String referenceContent;
}
