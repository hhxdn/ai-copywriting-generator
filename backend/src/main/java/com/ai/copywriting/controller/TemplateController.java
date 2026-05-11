package com.ai.copywriting.controller;

import com.ai.copywriting.dto.Result;
import com.ai.copywriting.entity.Template;
import com.ai.copywriting.mapper.TemplateMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/template")
@RequiredArgsConstructor
public class TemplateController {
    private final TemplateMapper templateMapper;

    @GetMapping("/list")
    public Result<List<Template>> getTemplateList(@RequestParam(required = false) Long categoryId) {
        LambdaQueryWrapper<Template> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Template::getStatus, 1);
        if (categoryId != null) {
            wrapper.eq(Template::getCategoryId, categoryId);
      }
      wrapper.orderByDesc(Template::getSort).orderByDesc(Template::getUseCount);
        List<Template> templates = templateMapper.selectList(wrapper);
      return Result.success(templates);
    }

    @GetMapping("/{id}")
    public Result<Template> getTemplateDetail(@PathVariable Long id) {
        Template template = templateMapper.selectById(id);
        return Result.success(template);
    }
}
