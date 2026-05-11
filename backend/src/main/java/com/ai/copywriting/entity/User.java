package com.ai.copywriting.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("user")
public class User {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String openid;
    private String nickname;
    private String avatar;
    private String phone;
    private Integer userType;
    private LocalDateTime vipExpireTime;
    private Integer dailyLimit;
  private Integer dailyUsed;
    private Integer totalUsed;
    private Integer bonusCount;
    private Integer adCountToday;
    private LocalDateTime lastAdTime;
    private Integer status;
    private LocalDateTime registerTime;
    private LocalDateTime lastLoginTime;
    @TableLogic
    private Integer deleted;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
