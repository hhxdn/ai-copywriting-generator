package com.ai.copywriting.service;

import com.ai.copywriting.entity.User;
import com.ai.copywriting.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class QuotaService {
  private final UserMapper userMapper;
    private final StringRedisTemplate redisTemplate;

    @Value("${business.free-daily-limit}")
    private Integer freeDailyLimit;

    @Value("${business.vip-daily-limit}")
    private Integer vipDailyLimit;

    @Value("${business.ad-reward-count}")
    private Integer adRewardCount;

    @Value("${business.ad-daily-limit}")
    private Integer adDailyLimit;

    @Value("${business.ad-cooldown}")
    private Integer adCooldown;

    public boolean checkAndConsumeQuota(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
        return false;
        }

      checkAndResetDailyQuota(user);
        int availableCount = getAvailableCount(user);
        if (availableCount <= 0) {
          return false;
        }

        if (user.getBonusCount() > 0) {
            user.setBonusCount(user.getBonusCount() - 1);
        } else {
         user.setDailyUsed(user.getDailyUsed() + 1);
        }
        user.setTotalUsed(user.getTotalUsed() + 1);
        userMapper.updateById(user);
        return true;
    }

    public int getAvailableCount(User user) {
        checkAndResetDailyQuota(user);
        int dailyRemaining = user.getDailyLimit() - user.getDailyUsed();
      return Math.max(0, dailyRemaining) + user.getBonusCount();
    }

    @Transactional
    public boolean watchAdReward(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            return false;
        }

        if (user.getUserType() > 0) {
          throw new RuntimeException("会员用户无需看广告");
        }

        checkAndResetDailyQuota(user);

        if (user.getAdCountToday() >= adDailyLimit) {
            throw new RuntimeException("今日看广告次数已达上限");
        }

        if (user.getLastAdTime() != null) {
            long seconds = Duration.between(user.getLastAdTime(), LocalDateTime.now()).getSeconds();
            if (seconds < adCooldown) {
                throw new RuntimeException("广告冷却中,请稍后再试");
            }
        }

        user.setBonusCount(user.getBonusCount() + adRewardCount);
        user.setAdCountToday(user.getAdCountToday() + 1);
        user.setLastAdTime(LocalDateTime.now());
      userMapper.updateById(user);
        return true;
    }

    private void checkAndResetDailyQuota(User user) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime todayStart = now.with(LocalTime.MIN);

        if (user.getLastLoginTime() == null || user.getLastLoginTime().isBefore(todayStart)) {
         user.setDailyUsed(0);
          user.setAdCountToday(0);

        if (user.getUserType() > 0 && user.getVipExpireTime() != null) {
                if (user.getVipExpireTime().isBefore(now)) {
                    user.setUserType(0);
                user.setDailyLimit(freeDailyLimit);
                } else {
                user.setDailyLimit(vipDailyLimit);
                }
            } else {
                user.setDailyLimit(freeDailyLimit);
            }
            userMapper.updateById(user);
        }
    }

    public void refundQuota(Long userId) {
        User user = userMapper.selectById(userId);
        if (user != null) {
            if (user.getDailyUsed() > 0) {
                user.setDailyUsed(user.getDailyUsed() - 1);
            }
            if (user.getTotalUsed() > 0) {
                user.setTotalUsed(user.getTotalUsed() - 1);
            }
            userMapper.updateById(user);
        }
    }
}
