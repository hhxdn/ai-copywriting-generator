# AI文案生成小程序

## 项目简介
AI文案生成小程序是一款面向自媒体创作者、电商运营、职场人士、探店博主等用户群体的智能文案创作工具。

## 技术栈
### 后端
- Spring Boot 3.2
- MySQL 8.0
- Redis 7.0
- MyBatis Plus
- Spring Security + JWT
- 通义千问API (文案生成)

### 管理后台
- Vue 3
- Element Plus
- Vite
- Pinia
- Vue Router

### 小程序端
- 微信小程序原生开发
- WeUI组件库

## 项目结构
```
ai-copywriting-generator/
├── backend/                 # 后端服务
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/
│   │   │   │   └── com/ai/copywriting/
│   │   │   │       ├── controller/     # 控制器
│   │   │   │       ├── service/        # 业务逻辑
│   │   │   │       ├── mapper/         # 数据访问
│   │   │   │       ├── entity/         # 实体类
│   │   │   │       ├── dto/        # 数据传输对象
│   │   │   │       ├── config/         # 配置类
│   │   │   │       ├── security/       # 安全配置
│   │   │   │       ├── utils/          # 工具类
│   │   │       └── CopywritingApplication.java
│   │   │   └── resources/
│   │   │       ├── application.yml
│   │   │       ├── application-dev.yml
│   │   │       └── mapper/             # MyBatis XML
│   │   └── test/
│   └── pom.xml
├── admin-web/           # 管理后台
│   ├── src/
│   │   ├── api/            # API接口
│   │   ├── assets/         # 静态资源
│   │   ├── components/     # 组件
│   │   ├── router/         # 路由
│   │   ├── stores/         # 状态管理
│   │   ├── utils/        # 工具函数
│   │   ├── views/          # 页面
│   │   ├── App.vue
│   │   └── main.js
│   ├── package.json
│   └── vite.config.js
├── miniprogram/            # 小程序端
│   ├── pages/              # 页面
│   ├── components/         # 组件
│   ├── utils/              # 工具函数
│   ├── api/                # API接口
│   ├── app.js
│   ├── app.json
│   └── app.wxss
├── docs/             # 文档
│   ├── api/                # API文档
│   ├── database/         # 数据库设计
│   └── PRD.md              # 产品需求文档
└── README.md
```

## 核心功能
- 文案生成(模板生成/自定义生成)
- AI工具箱(润色/扩写/精简/续写/仿写/降重/起名/关键词提取)
- 文案管理(历史记录/收藏/编辑)
- 会员系统(次数控制/权益管理)
- 广告变现(激励视频)
- 管理后台(数据看板/用户管理/内容管理/订单管理)

## 快速开始

### 后端启动
```bash
cd backend
mvn spring-boot:run
```

### 管理后台启动
```bash
cd admin-web
npm install
npm run dev
```

### 小程序启动
1. 使用微信开发者工具打开 miniprogram 目录
2. 配置 AppID
3. 编译运行

## 环境要求
- JDK 17+
- Node.js 18+
- MySQL 8.0+
- Redis 7.0+
- 微信开发者工具

## 配置说明
详见各模块的配置文件说明

## License
MIT
