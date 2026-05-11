package com.ai.copywriting.controller;

import com.ai.copywriting.dto.AIToolRequest;
import com.ai.copywriting.dto.GenerateRequest;
import com.ai.copywriting.dto.Result;
import com.ai.copywriting.service.GenerationService;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/generation")
@RequiredArgsConstructor
public class GenerationController {
  private final GenerationService generationService;

    @PostMapping("/template")
    public Result<List<String>> generateByTemplate(@Validated @RequestBody GenerateRequest request,
                                @RequestAttribute Long userId) {
        List<String> results = generationService.generateByTemplate(
                userId, request.getTemplateId(), request.getInputContent(), request.getCount()
        );
        return Result.success(results);
    }

    @PostMapping("/custom")
    public Result<String> generateCustom(@Validated @RequestBody GenerateRequest request,
                              @RequestAttribute Long userId) {
        String result = generationService.generateCustom(
            userId, request.getInputContent(), request.getStyle(), request.getWordCount()
        );
        return Result.success(result);
    }

    @PostMapping("/tool")
    public Result<String> useAITool(@Validated @RequestBody AIToolRequest request,
                                   @RequestAttribute Long userId) {
        String result = generationService.useAITool(
                userId, request.getToolType(), request.getInputContent(),
                request.getTargetWordCount(), request.getReferenceContent()
        );
        return Result.success(result);
    }
}
