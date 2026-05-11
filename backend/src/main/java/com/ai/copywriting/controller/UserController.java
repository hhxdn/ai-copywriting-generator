package com.ai.copywriting.controller;

import com.ai.copywriting.dto.Result;
import com.ai.copywriting.entity.User;
import com.ai.copywriting.mapper.UserMapper;
import com.ai.copywriting.service.QuotaService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
public class UserController {
    private final UserMapper userMapper;
    private final QuotaService quotaService;

  @GetMapping("/info")
    public Result<User> getUserInfo(@RequestAttribute Long userId) {
        User user = userMapper.selectById(userId);
        return Result.success(user);
    }

    @GetMapping("/quota")
    public Result<Map<String, Object>> getQuota(@RequestAttribute Long userId) {
        User user = userMapper.selectById(userId);
        int availableCount = quotaService.getAvailableCount(user);

        Map<String, Object> result = new HashMap<>();
        result.put("dailyLimit", user.getDailyLimit());
        result.put("dailyUsed", user.getDailyUsed());
      result.put("bonusCount", user.getBonusCount());
        result.put("availableCount", availableCount);
        result.put("adCountToday", user.getAdCountToday());
        return Result.success(result);
    }

    @PostMapping("/ad-reward")
    public Result<Void> watchAdReward(@RequestAttribute Long userId) {
        quotaService.watchAdReward(userId);
        return Result.success();
    }
}
