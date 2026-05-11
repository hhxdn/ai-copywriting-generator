package com.ai.copywriting.service;

import com.ai.copywriting.entity.SensitiveWord;
import com.ai.copywriting.mapper.SensitiveWordMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import javax.annotation.PostConstruct;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Slf4j
@Service
@RequiredArgsConstructor
public class SensitiveWordService {
    private final SensitiveWordMapper sensitiveWordMapper;
    private final Set<String> sensitiveWords = new HashSet<>();

    @Value("${business.sensitive-word-filter}")
    private Boolean filterEnabled;

    @PostConstruct
    public void init() {
        loadSensitiveWords();
    }

    public void loadSensitiveWords() {
        List<SensitiveWord> words = sensitiveWordMapper.selectList(
                new LambdaQueryWrapper<SensitiveWord>().eq(SensitiveWord::getStatus, 1)
        );
        sensitiveWords.clear();
        words.forEach(word -> sensitiveWords.add(word.getWord()));
        log.info("加载敏感词库完成,共{}个敏感词", sensitiveWords.size());
    }

    public boolean containsSensitiveWord(String content) {
        if (!filterEnabled || content == null || content.isEmpty()) {
            return false;
     }
        for (String word : sensitiveWords) {
        if (content.contains(word)) {
          log.warn("检测到敏感词: {}", word);
           return true;
            }
        }
        return false;
    }

    public String filterSensitiveWord(String content) {
        if (!filterEnabled || content == null || content.isEmpty()) {
            return content;
        }
        String result = content;
        for (String word : sensitiveWords) {
       if (result.contains(word)) {
                result = result.replace(word, "***");
            }
        }
        return result;
    }
}
