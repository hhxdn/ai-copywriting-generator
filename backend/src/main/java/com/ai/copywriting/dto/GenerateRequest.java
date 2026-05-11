package com.ai.copywriting.dto;

import lombok.Data;
import javax.validation.constraints.NotBlank;

@Data
public class GenerateRequest {
    private Long templateId;
    @NotBlank(message = "输入内容不能为空")
    private String inputContent;
    private String style;
    private Integer wordCount;
    private Integer count = 1;
}
