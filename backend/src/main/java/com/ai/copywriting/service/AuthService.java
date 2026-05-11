package com.ai.copywriting.service;

import cn.hutool.http.HttpUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.ai.copywriting.entity.User;
import com.ai.copywriting.mapper.UserMapper;
import com.ai.copywriting.utils.JwtUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {
    private final UserMapper userMapper;
    private final JwtUtil jwtUtil;

    @Value("${wechat.appid}")
    private String appid;

    @Value("${wechat.secret}")
    private String secret;

    @Value("${business.new-user-bonus}")
    private Integer newUserBonus;

    @Value("${business.free-daily-limit}")
    private Integer freeDailyLimit;

    @Transactional
    public Map<String, Object> login(String code, String nickname, String avatar) {
        String openid = getOpenidByCode(code);
        if (openid == null) {
            throw new RuntimeException("微信登录失败");
        }

        User user = userMapper.selectOne(new LambdaQueryWrapper<User>().eq(User::getOpenid, openid));
        boolean isNewUser = false;

        if (user == null) {
            user = new User();
            user.setOpenid(openid);
       user.setNickname(nickname);
            user.setAvatar(avatar);
          user.setUserType(0);
            user.setDailyLimit(freeDailyLimit);
       user.setDailyUsed(0);
            user.setTotalUsed(0);
            user.setBonusCount(newUserBonus);
            user.setAdCountToday(0);
          user.setStatus(1);
         user.setRegisterTime(LocalDateTime.now());
            user.setLastLoginTime(LocalDateTime.now());
            userMapper.insert(user);
            isNewUser = true;
        } else {
            user.setLastLoginTime(LocalDateTime.now());
            if (nickname != null) user.setNickname(nickname);
            if (avatar != null) user.setAvatar(avatar);
            userMapper.updateById(user);
        }

        String token = jwtUtil.generateToken(user.getId());

        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("user", user);
      result.put("isNewUser", isNewUser);
        return result;
  }

    private String getOpenidByCode(String code) {
        String url = String.format(
                "https://api.weixin.qq.com/sns/jscode2session?appid=%s&secret=%s&js_code=%s&grant_type=authorization_code",
                appid, secret, code
        );
        try {
            String response = HttpUtil.get(url);
            JSONObject json = JSONUtil.parseObj(response);
          if (json.containsKey("openid")) {
           return json.getStr("openid");
            }
       log.error("获取openid失败: {}", response);
            return null;
        } catch (Exception e) {
            log.error("调用微信接口失败", e);
            return null;
        }
    }
}
