# AI文案生成小程序 - 部署指南

## 环境要求

### 后端
- JDK 17+
- Maven 3.6+
- MySQL 8.0+
- Redis 7.0+

### 管理后台
- Node.js 18+
- npm 或 pnpm

### 小程序
- 微信开发者工具

## 一、数据库初始化

1. 创建数据库
```bash
mysql -u root -p
```

2. 执行SQL脚本
```bash
mysql -u root -p < docs/database/schema.sql
```

3. 验证数据库
```sql
USE ai_copywriting;
SHOW TABLES;
```

## 二、后端部署

### 1. 配置环境变量

创建 `backend/src/main/resources/application-prod.yml`:

```yaml
spring:
  datasource:
    url: jdbc:mysql://your-host:3306/ai_copywriting?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai
    username: your-username
    password: your-password

  data:
    redis:
      host: your-redis-host
      port: 6379
      password: your-redis-password

jwt:
  secret: your-jwt-secret-key-at-least-32-characters

wechat:
  appid: your-wechat-appid
  secret: your-wechat-secret

dashscope:
  api-key: your-dashscope-api-key
```

### 2. 编译打包

```bash
cd backend
mvn clean package -DskipTests
```

### 3. 运行

```bash
java -jar target/copywriting-backend-1.0.0.jar --spring.profiles.active=prod
```

或使用 systemd 服务:

```bash
sudo vim /etc/systemd/system/ai-copywriting.service
```

```ini
[Unit]
Description=AI Copywriting Backend
After=network.target

[Service]
Type=simple
User=your-user
WorkingDirectory=/path/to/backend
ExecStart=/usr/bin/java -jar /path/to/backend/target/copywriting-backend-1.0.0.jar --spring.profiles.active=prod
Restart=on-failure

[Install]
WantedBy=multi-user.target
```

```bash
sudo systemctl daemon-reload
sudo systemctl start ai-copywriting
sudo systemctl enable ai-copywriting
```

### 4. 验证

```bash
curl http://localhost:8080/api/health
```

## 三、管理后台部署

### 1. 安装依赖

```bash
cd admin-web
npm install
```

### 2. 配置API地址

修改 `admin-web/vite.config.js`:

```javascript
export default defineConfig({
  server: {
    proxy: {
      '/api': {
        target: 'http://your-backend-host:80',
        changeOrigin: true
      }
    }
  }
})
```

### 3. 构建

```bash
npm run build
```

### 4. 部署到Nginx

```bash
sudo cp -r dist/* /var/www/ai-copywriting-admin/
```

Nginx配置:

```nginx
server {
    listen 80;
    server_name admin.your-domain.com;

    root /var/www/ai-copywriting-admin;
    index index.html;

    location / {
        try_files $uri $uri/ /index.html;
    }
    location /api {
        proxy_pass http://localhost:8080;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
    }
}
```

```bash
sudo nginx -t
sudo systemctl reload nginx
```

## 四、小程序部署

### 1. 配置AppID

修改 `miniprogram/project.config.json`:

```json
{
  "appid": "your-wechat-appid"
}
```

### 2. 配置API地址

修改 `miniprogram/app.js`:

```javascript
App({
  globalData: {
    baseUrl: 'https://api.your-domain.com/api'
  }
})
```

### 3. 上传代码

1. 使用微信开发者工具打开 `miniprogram` 目录
2. 点击"上传"按钮
3. 填写版本号和项目备注
4. 上传成功后登录微信公众平台提交审核

### 4. 配置服务器域名
在微信公众平台 -> 开发 -> 开发管理 -> 服务器域名中配置:

- request合法域名: `https://api.your-domain.com`
- uploadFile合法域名: `https://api.your-domain.com`
- downloadFile合法域名: `https://api.your-domain.com`

## 五、通义千问API配置

### 1. 获取API Key

访问 https://dashscope.console.aliyun.com/ 获取API Key

### 2. 配置到后端

在 `application-prod.yml` 中配置:

```yaml
dashscope:
  api-key: sk-xxxxxxxxxxxxxx
  model: qwen-plus
```

## 六、监控与日志

### 1. 查看后端日志

```bash
tail -f logs/spring.log
```

### 2. 查看Nginx日志

```bash
tail -f /var/log/nginx/access.log
tail -f /var/log/nginx/error.log
```

### 3. 监控数据库

```sql
-- 查看连接数
SHOW STATUS LIKE 'Threads_connected';

-- 查看慢查询
SHOW VARIABLES LIKE 'slow_query_log';
```

## 七、常见问题

### 1. 数据库连接失败

检查MySQL是否启动:
```bash
sudo systemctl status mysql
```

检查防火墙:
```bash
sudo ufw allow 3306
```

### 2. Redis连接失败

检查Redis是否启动:
```bash
sudo systemctl status redis
```

### 3. 小程序请求失败

- 检查服务器域名是否配置
- 检查HTTPS证书是否有效
- 检查后端API是否正常

### 4. AI生成失败

- 检查通义千问API Key是否正确
- 检查API余额是否充足
- 查看后端日志排查错误

## 八、性能优化

### 1. 数据库优化

```sql
-- 添加索引
CREATE INDEX idx_user_openid ON user(openid);
CREATE INDEX idx_record_user_time ON generation_record(user_id, create_time);

-- 定期清理历史数据
DELETE FROM generation_record WHERE create_time < DATE_SUB(NOW(), INTERVAL 90 DAY);
```

### 2. Redis缓存

- 缓存热门模板
- 缓存用户信息
- 缓存敏感词库

### 3. Nginx优化

```nginx
# 开启gzip压缩
gzip on;
gzip_types text/plain text/css application/json application/javascript;

# 静态资源缓存
location ~* \.(jpg|jpeg|png|gif|ico|css|js)$ {
  expires 7d;
}
```

## 九、备份策略

### 1. 数据库备份

```bash
# 每日备份
0 2 * * * mysqldump -u root -p ai_copywriting > /backup/db_$(date +\%Y\%m\%d).sql
```

### 2. 代码备份

```bash
# 使用Git管理代码
git add .
git commit -m "update"
git push origin main
```

## 十、安全建议

1. 使用HTTPS
2. 定期更新依赖包
3. 限制API访问频率
4. 定期备份数据
5. 监控异常访问
6. 使用强密码
7. 定期更新JWT密钥

## 联系方式

如有问题,请联系技术支持。
