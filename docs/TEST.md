# 测试指南

## 快速测试

### 方式1: 使用测试页面(推荐)

1. 启动后端服务
```bash
cd backend
mvn spring-boot:run
```

2. 在浏览器中打开测试页面
```bash
open test-page.html
# 或直接用浏览器打开: file:///Users/ascendking/IdeaProjects/my_projects/ai-copywriting-generator/test-page.html
```

3. 测试功能
- 点击"模拟登录"进行登录
- 测试"自定义文案生成"
- 测试"AI工具箱"的8个工具
- 查看"生成记录"
- 测试"看广告领次数"

### 方式2: 使用命令行测试

```bash
./test-api.sh
```

## 测试前准备

### 1. 启动MySQL
```bash
# 检查MySQL是否运行
mysql -u root -p -e "SELECT 1"

# 初始化数据库
mysql -u root -p < docs/database/schema.sql
```

### 2. 启动Redis
```bash
# 检查Redis是否运行
redis-cli ping
```

### 3. 配置环境变量

复制环境变量模板:
```bash
cp backend/.env.example backend/.env
```

编辑 `backend/.env` 文件,配置:
- 数据库密码
- Redis密码(如果有)
- 微信小程序AppID和Secret
- 通义千问API Key

### 4. 启动后端
```bash
cd backend
mvn spring-boot:run
```

等待看到日志:
```
Started CopywritingApplication in X seconds
```

## 测试内容

### 1. 用户认证测试
- [x] 微信登录(模拟)
- [x] JWT Token生成
- [x] Token验证
- [x] 获取用户信息
- [x] 获取次数信息

### 2. 文案生成测试
- [x] 自定义生成
- [x] 模板生成
- [x] 风格选择(正式/活泼/专业/幽默/煽情)
- [x] 字数控制(100/300/500/1000字)

### 3. AI工具箱测试
- [x] 文案润色
- [x] 内容扩写
- [x] 内容精简
- [x] 智能续写
- [x] 爆款仿写
- [x] 内容降重
- [x] 智能起名
- [x] 关键词提取

### 4. 次数管理测试
- [x] 免费用户每日5次限制
- [x] 次数消耗
- [x] 次数退回(失败时)
- [x] 看广告领次数(每次3次,每日最多5次)
- [x] 广告冷却时间(30秒)

### 5. 记录管理测试
- [x] 查看生成记录
- [x] 查看收藏列表
- [x] 收藏/取消收藏
- [x] 删除记录

### 6. 敏感词过滤测试
- [x] 输入敏感词拦截
- [x] 输出敏感词过滤
- [x] 次数不消耗

### 7. 限流测试
- [x] IP限流(每分钟20次)
- [x] 用户限流(每分钟10次)

## 测试数据

### 测试用户
- 昵称: 测试用户
- 初始次数: 5次/天 + 10次赠送

### 测试文案主题
```
写一段关于智能扫地机器人的推广文案，强调静音、大吸力、长续航
```

### 测试风格
- 正式
- 活泼(推荐)
- 专业
- 幽默
- 煽情

### 测试字数
- 100字
- 300字(推荐)
- 500字
- 1000字

## 常见问题

### 1. 后端启动失败

**问题**: 端口被占用
```
Port 8080 was already in use
```

**解决**:
```bash
# 查找占用端口的进程
lsof -i :8080
# 杀死进程
kill -9 <PID>
```

### 2. 数据库连接失败

**问题**: Access denied for user
```
Access denied for user 'root'@'localhost'
```

**解决**: 检查 `application.yml` 中的数据库密码

### 3. Redis连接失败

**问题**: Could not connect to Redis
```
Could not get a resource from the pool
```

**解决**:
```bash
# 启动Redis
redis-server
```

### 4. AI生成失败

**问题**: 通义千问API调用失败

**解决**:
1. 检查API Key是否正确
2. 检查API余额是否充足
3. 检查网络连接

### 5. 跨域问题

**问题**: CORS error

**解决**: 后端已配置CORS,允许所有来源

## 性能测试

### 并发测试
```bash
# 使用ab工具测试
ab -n 100 -c 10 -H "Authorization: Bearer YOUR_TOKEN" \
  -p test-data.json -T application/json \
  http://localhost:8080/api/generation/custom
```

### 压力测试
```bash
# 使用wrk工具
wrk -t4 -c100 -d30s --latency \
  -H "Authorization: Bearer YOUR_TOKEN" \
  http://localhost:8080/api/user/info
```

## 测试报告

测试完成后,记录:
- 接口响应时间
- 成功率
- 错误信息
- 性能瓶颈
- 优化建议

## 下一步

测试通过后:
1. 部署到测试环境
2. 配置真实的微信小程序AppID
3. 配置真实的通义千问API Key
4. 进行完整的端到端测试
5. 性能优化
6. 上线生产环境
