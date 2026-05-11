package com.ai.copywriting.service;

import com.ai.copywriting.entity.GenerationRecord;
import com.ai.copywriting.entity.Template;
import com.ai.copywriting.mapper.GenerationRecordMapper;
import com.ai.copywriting.mapper.TemplateMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class GenerationService {
    private final AIService aiService;
    private final QuotaService quotaService;
    private final SensitiveWordService sensitiveWordService;
    private final GenerationRecordMapper recordMapper;
    private final TemplateMapper templateMapper;

    @Transactional
    public List<String> generateByTemplate(Long userId, Long templateId, String inputContent, Integer count) {
        if (!quotaService.checkAndConsumeQuota(userId)) {
            throw new RuntimeException("次数不足");
        }

        if (sensitiveWordService.containsSensitiveWord(inputContent)) {
            quotaService.refundQuota(userId);
            throw new RuntimeException("输入内容包含敏感词,请修改后重试");
        }

        Template template = templateMapper.selectById(templateId);
        if (template == null) {
       quotaService.refundQuota(userId);
          throw new RuntimeException("模板不存在");
        }

        String prompt = template.getPrompt().replace("{input}", inputContent);
        List<String> results = new ArrayList<>();

        for (int i = 0; i < count; i++) {
          try {
                long startTime = System.currentTimeMillis();
           String output = aiService.generate(prompt);
                long costTime = (int) (System.currentTimeMillis() - startTime);

                if (sensitiveWordService.containsSensitiveWord(output)) {
            log.warn("生成内容包含敏感词,重新生成");
                    i--;
              continue;
                }

                results.add(output);
                saveRecord(userId, templateId, 1, null, inputContent, output, null, costTime, 1, null);
            } catch (Exception e) {
                log.error("生成失败", e);
                saveRecord(userId, templateId, 1, null, inputContent, null, null, 0, 0, e.getMessage());
                quotaService.refundQuota(userId);
                throw new RuntimeException("生成失败: " + e.getMessage());
          }
        }

        return results;
    }

    @Transactional
    public String generateCustom(Long userId, String inputContent, String style, Integer wordCount) {
        if (!quotaService.checkAndConsumeQuota(userId)) {
            throw new RuntimeException("次数不足");
        }

        if (sensitiveWordService.containsSensitiveWord(inputContent)) {
            quotaService.refundQuota(userId);
            throw new RuntimeException("输入内容包含敏感词,请修改后重试");
        }

        String prompt = buildCustomPrompt(inputContent, style, wordCount);

        try {
          long startTime = System.currentTimeMillis();
            String output = aiService.generate(prompt);
          long costTime = (int) (System.currentTimeMillis() - startTime);

          if (sensitiveWordService.containsSensitiveWord(output)) {
           quotaService.refundQuota(userId);
       throw new RuntimeException("生成内容包含敏感词,请更换主题重试");
            }

            saveRecord(userId, null, 2, null, inputContent, output, style, costTime, 1, null);
         return output;
      } catch (Exception e) {
          log.error("生成失败", e);
            saveRecord(userId, null, 2, null, inputContent, null, style, 0, 0, e.getMessage());
            quotaService.refundQuota(userId);
            throw new RuntimeException("生成失败: " + e.getMessage());
        }
    }

    @Transactional
    public String useAITool(Long userId, String toolType, String inputContent, Integer targetWordCount, String referenceContent) {
     if (!quotaService.checkAndConsumeQuota(userId)) {
          throw new RuntimeException("次数不足");
        }

        if (sensitiveWordService.containsSensitiveWord(inputContent)) {
            quotaService.refundQuota(userId);
            throw new RuntimeException("输入内容包含敏感词");
        }

        try {
            long startTime = System.currentTimeMillis();
            String output = executeAITool(toolType, inputContent, targetWordCount, referenceContent);
            long costTime = (int) (System.currentTimeMillis() - startTime);

            saveRecord(userId, null, 3, toolType, inputContent, output, null, costTime, 1, null);
         return output;
        } catch (Exception e) {
        log.error("AI工具执行失败", e);
        saveRecord(userId, null, 3, toolType, inputContent, null, null, 0, 0, e.getMessage());
       quotaService.refundQuota(userId);
            throw new RuntimeException("执行失败: " + e.getMessage());
        }
    }

    private String executeAITool(String toolType, String inputContent, Integer targetWordCount, String referenceContent) {
        return switch (toolType) {
            case "polish" -> aiService.polish(inputContent);
            case "expand" -> aiService.expand(inputContent, targetWordCount);
         case "simplify" -> aiService.simplify(inputContent, targetWordCount);
            case "continue" -> aiService.continueWrite(inputContent, targetWordCount);
            case "imitate" -> aiService.imitate(referenceContent, inputContent);
            case "reduce" -> aiService.reduceRepetition(inputContent);
            case "name" -> aiService.generateName(inputContent, referenceContent);
       case "keywords" -> aiService.extractKeywords(inputContent);
            default -> throw new RuntimeException("不支持的工具类型");
        };
    }

    private String buildCustomPrompt(String inputContent, String style, Integer wordCount) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("请根据以下需求创作文案:\n\n");
        prompt.append("主题: ").append(inputContent).append("\n");
        if (style != null) {
            prompt.append("风格: ").append(style).append("\n");
        }
        if (wordCount != null) {
            prompt.append("字数要求: 约").append(wordCount).append("字\n");
        }
        return prompt.toString();
    }
    private void saveRecord(Long userId, Long templateId, Integer generationType, String toolType,
                String inputContent, String outputContent, String style, long costTime,
                          Integer status, String errorMsg) {
        GenerationRecord record = new GenerationRecord();
        record.setUserId(userId);
      record.setTemplateId(templateId);
      record.setGenerationType(generationType);
        record.setToolType(toolType);
        record.setInputContent(inputContent);
        record.setOutputContent(outputContent);
        record.setWordCount(outputContent != null ? outputContent.length() : 0);
        record.setStyle(style);
        record.setCostTime((int) costTime);
        record.setStatus(status);
        record.setErrorMsg(errorMsg);
      record.setIsFavorite(0);
      recordMapper.insert(record);
    }
}
