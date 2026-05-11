package com.ai.copywriting.service;

import com.alibaba.dashscope.aigc.generation.Generation;
import com.alibaba.dashscope.aigc.generation.GenerationParam;
import com.alibaba.dashscope.aigc.generation.GenerationResult;
import com.alibaba.dashscope.common.Message;
import com.alibaba.dashscope.common.Role;
import com.alibaba.dashscope.exception.ApiException;
import com.alibaba.dashscope.exception.NoApiKeyException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.util.Arrays;

@Slf4j
@Service
@RequiredArgsConstructor
public class AIService {
    @Value("${dashscope.api-key}")
    private String apiKey;

    @Value("${dashscope.model}")
    private String model;

    public String generate(String prompt) {
        try {
            Generation gen = new Generation();
            Message systemMsg = Message.builder()
               .role(Role.SYSTEM.getValue())
            .content("你是一个专业的文案创作助手,擅长创作各类营销文案、自媒体内容、商业文案等。请根据用户需求生成高质量的文案内容。")
                    .build();
            Message userMsg = Message.builder()
                    .role(Role.USER.getValue())
              .content(prompt)
                  .build();

            GenerationParam param = GenerationParam.builder()
            .apiKey(apiKey)
                  .model(model)
                    .messages(Arrays.asList(systemMsg, userMsg))
                    .resultFormat(GenerationParam.ResultFormat.MESSAGE)
                    .build();

       GenerationResult result = gen.call(param);
            String output = result.getOutput().getChoices().get(0).getMessage().getContent();
            log.info("AI生成成功,tokens: {}", result.getUsage().getTotalTokens());
            return output;
        } catch (ApiException | NoApiKeyException e) {
            log.error("AI生成失败", e);
            throw new RuntimeException("AI生成失败: " + e.getMessage());
        }
    }

    public String polish(String content) {
        String prompt = String.format("请对以下文案进行润色优化,提升专业度和可读性,保持原意不变:\n\n%s", content);
        return generate(prompt);
    }

    public String expand(String content, Integer targetWordCount) {
        String prompt = String.format("请将以下简短内容扩写为约%d字的详细文案:\n\n%s", targetWordCount, content);
      return generate(prompt);
    }

    public String simplify(String content, Integer targetWordCount) {
        String prompt = String.format("请将以下文案精简为约%d字,保留核心内容:\n\n%s", targetWordCount, content);
        return generate(prompt);
    }

    public String continueWrite(String content, Integer wordCount) {
        String prompt = String.format("请根据以下已有内容,续写约%d字的后续内容,保持风格一致:\n\n%s", wordCount, content);
        return generate(prompt);
    }

    public String imitate(String reference, String topic) {
        String prompt = String.format("请参考以下爆款文案的风格和结构,为主题'%s'创作一篇类似的文案:\n\n参考文案:\n%s", topic, reference);
        return generate(prompt);
    }

  public String reduceRepetition(String content) {
        String prompt = String.format("请对以下文案进行降重处理,保持原意但用不同的表达方式:\n\n%s", content);
        return generate(prompt);
    }

    public String generateName(String industry, String keywords) {
     String prompt = String.format("请为%s行业生成10个创意名称,关键词:%s。要求:简洁易记、有创意、符合行业特点。请按以下格式输出:\n1. 名称 - 含义解释", industry, keywords);
        return generate(prompt);
  }

    public String extractKeywords(String content) {
        String prompt = String.format("请从以下文案中提取10-20个核心关键词,按重要性排序:\n\n%s", content);
        return generate(prompt);
    }
}
