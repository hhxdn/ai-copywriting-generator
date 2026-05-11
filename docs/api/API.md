# AI文案生成小程序 - API文档

## 基础信息

- 基础URL: `http://localhost:8080/api`
- 认证方式: JWT Token (Header: `Authorization: Bearer {token}`)
- 响应格式: JSON

## 响应结构

```json
{
  "code": 200,
  "message": "success",
  "data": {}
}
```

## 一、认证接口

### 1.1 微信登录

**接口**: `POST /auth/login`

**请求参数**:
```json
{
  "code": "微信登录code",
  "nickname": "用户昵称",
  "avatar": "头像URL"
}
```

**响应**:
```json
{
  "code": 200,
  "data": {
    "token": "jwt-token",
    "user": {
      "id": 1,
      "openid": "xxx",
      "nickname": "用户1",
      "userType": 0,
      "dailyLimit": 5
    },
    "isNewUser": true
  }
}
```

## 二、用户接口

### 2.1 获取用户信息

**接口**: `GET /user/info`

**响应**:
```json
{
  "code": 200,
  "data": {
    "id": 1,
    "nickname": "用户1",
    "avatar": "xxx",
    "userType": 0,
    "dailyLimit": 5,
    "dailyUsed": 2,
    "totalUsed": 45
  }
```

### 2.2 获取次数信息

**接口**: `GET /user/quota`

**响应**:
```json
{
  "code": 200,
  "data": {
    "dailyLimit": 5,
    "dailyUsed": 2,
    "bonusCount": 10,
    "availableCount": 13,
    "adCountToday": 2
  }
}
```

### 2.3 看广告领次数

**接口**: `POST /user/ad-reward`

**响应**:
```json
{
  "code": 200,
  "message": "success"
}
```

## 三、模板接口

### 3.1 获取模板列表

**接口**: `GET /template/list`

**请求参数**:
- `categoryId` (可选): 分类ID

**响应**:
```json
{
  "code": 200,
  "data": [
    {
      "id": 1,
      "title": "小红书种草文案",
      "description": "适合小红书平台的种草文案",
      "categoryId": 1,
      "isVip": 0,
      "useCount": 1250
    }
  ]
}
```

### 3.2 获取模板详情

**接口**: `GET /template/{id}`

**响应**:
```json
{
  "code": 200,
  "data": {
    "id": 1,
    "title": "小红书种草文案",
    "description": "适合小红书平台的种草文案",
    "prompt": "请根据以下信息生成小红书种草文案: {input}",
    "params": "{}",
    "example": "示例文案..."
  }
}
```

## 四、生成接口

### 4.1 模板生成

**接口**: `POST /generation/template`

**请求参数**:
```json
{
  "templateId": 1,
  "inputContent": "推广智能扫地机器人,强调静音、大吸力、长续航",
  "count": 1
}
```

**响应**:
```json
{
  "code": 200,
  "data": [
    "生成的文案内容..."
  ]
}
```

### 4.2 自定义生成

**接口**: `POST /generation/custom`

**请求参数**:
```json
{
  "inputContent": "写一篇关于智能扫地机器人的推广文案",
  "style": "活泼",
  "wordCount": 300
}
```

**响应**:
```json
{
  "code": 200,
  "data": "生成的文案内容..."
}
```

### 4.3 AI工具

**接口**: `POST /generation/tool`

**请求参数**:
```json
{
  "toolType": "polish",
  "inputContent": "原始文案内容",
  "targetWordCount": 500,
  "referenceContent": "参考内容"
}
```

**工具类型**:
- `polish`: 文案润色
- `expand`: 内容扩写
- `simplify`: 内容精简
- `continue`: 智能续写
- `imitate`: 爆款仿写
- `reduce`: 内容降重
- `name`: 智能起名
- `keywords`: 关键词提取

**响应**:
```json
{
  "code": 200,
  "data": "处理后的文案内容..."
}
```

## 五、记录接口

### 5.1 获取生成记录

**接口**: `GET /record/list`

**请求参数**:
- `page`: 页码 (默认1)
- `size`: 每页数量 (默认20)

**响应**:
```json
{
  "code": 200,
  "data": {
    "records": [
      {
        "id": 1,
        "generationType": 1,
        "inputContent": "输入内容",
        "outputContent": "输出内容",
        "wordCount": 320,
      "isFavorite": 0,
        "createTime": "2026-05-11T10:00:00"
      }
    ],
    "total": 100,
    "current": 1,
    "size": 20
  }
}
```

### 5.2 获取收藏列表

**接口**: `GET /record/favorite`

**请求参数**: 同5.1

**响应**: 同5.1

### 5.3 切换收藏状态

**接口**: `POST /record/{id}/favorite`

**响应**:
```json
{
  "code": 200,
  "message": "success"
}
```

### 5.4 删除记录

**接口**: `DELETE /record/{id}`

**响应**:
```json
{
  "code": 200,
  "message": "success"
}
```

## 错误码

| 错误码 | 说明 |
|-------|------|
| 200 | 成功 |
| 400 | 参数错误 |
| 401 | 未登录或token过期 |
| 403 | 无权限 |
| 500 | 服务器错误 |

## 常见错误

### 次数不足
```json
{
  "code": 500,
  "message": "次数不足"
}
```

### 包含敏感词
```json
{
  "code": 500,
  "message": "输入内容包含敏感词,请修改后重试"
}
```

### 请求过于频繁
```json
{
  "code": 500,
  "message": "操作过于频繁,请稍后再试"
}
```
