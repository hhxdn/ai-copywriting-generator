package com.ai.copywriting.controller;

import com.ai.copywriting.dto.Result;
import com.ai.copywriting.entity.GenerationRecord;
import com.ai.copywriting.mapper.GenerationRecordMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/record")
@RequiredArgsConstructor
public class RecordController {
    private final GenerationRecordMapper recordMapper;

    @GetMapping("/list")
    public Result<Page<GenerationRecord>> getRecordList(@RequestAttribute Long userId,
                                        @RequestParam(defaultValue = "1") Integer page,
                                   @RequestParam(defaultValue = "20") Integer size) {
        Page<GenerationRecord> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<GenerationRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(GenerationRecord::getUserId, userId)
                .eq(GenerationRecord::getStatus, 1)
              .orderByDesc(GenerationRecord::getCreateTime);
        Page<GenerationRecord> result = recordMapper.selectPage(pageParam, wrapper);
        return Result.success(result);
    }

    @GetMapping("/favorite")
    public Result<Page<GenerationRecord>> getFavoriteList(@RequestAttribute Long userId,
                                        @RequestParam(defaultValue = "1") Integer page,
                                         @RequestParam(defaultValue = "20") Integer size) {
        Page<GenerationRecord> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<GenerationRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(GenerationRecord::getUserId, userId)
            .eq(GenerationRecord::getIsFavorite, 1)
          .orderByDesc(GenerationRecord::getCreateTime);
        Page<GenerationRecord> result = recordMapper.selectPage(pageParam, wrapper);
        return Result.success(result);
    }

    @PostMapping("/{id}/favorite")
    public Result<Void> toggleFavorite(@PathVariable Long id, @RequestAttribute Long userId) {
        GenerationRecord record = recordMapper.selectById(id);
        if (record != null && record.getUserId().equals(userId)) {
            record.setIsFavorite(record.getIsFavorite() == 1 ? 0 : 1);
       recordMapper.updateById(record);
        }
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> deleteRecord(@PathVariable Long id, @RequestAttribute Long userId) {
        GenerationRecord record = recordMapper.selectById(id);
        if (record != null && record.getUserId().equals(userId)) {
            recordMapper.deleteById(id);
        }
        return Result.success();
    }
}
