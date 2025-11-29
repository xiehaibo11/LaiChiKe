# 团伙伴 (TuanHuoBan)

<div align="center">
  <img src="docs/images/logo.png" alt="团伙伴Logo" width="200"/>

  <h3>一站式本地生活服务平台</h3>

  [![License](https://img.shields.io/badge/license-MIT-blue.svg)](LICENSE)
  [![Node.js](https://img.shields.io/badge/node.js-18+-green.svg)](https://nodejs.org/)
  [![Vue.js](https://img.shields.io/badge/vue.js-3.x-brightgreen.svg)](https://vuejs.org/)
  [![Docker](https://img.shields.io/badge/docker-ready-blue.svg)](https://www.docker.com/)
</div>

## 项目简介

团伙伴是一个综合性的本地生活服务平台，连接用户与本地商家，提供餐饮、酒店、娱乐等多种服务。平台包含用户端Android应用、商家端微信小程序和管理后台Web系统。

## 功能特性

### 🎯 核心功能
- **智能推荐**: 基于用户偏好和位置的个性化推荐
- **在线预订**: 实时查看商家服务状态，便捷预订
- **安全支付**: 支持微信支付、支付宝等多种支付方式
- **评价体系**: 真实用户评价，帮助选择优质服务
- **订单追踪**: 实时订单状态更新，服务进度透明

### 🏪 商家服务
- **店铺管理**: 完善的商家信息展示系统
- **服务发布**: 灵活的服务项目和价格设置
- **订单处理**: 高效的订单管理和确认系统
- **数据分析**: 详细的经营数据报表和趋势分析
- **营销工具**: 优惠券、促销活动等营销功能

### 📱 多端覆盖
- **Android用户端**: 原生Kotlin应用，流畅的用户体验
- **微信小程序商家端**: 便捷的移动端管理工具
- **Web管理后台**: 强大的数据管理和分析平台

## 技术架构

### 后端技术栈
- **框架**: NestJS (Node.js + TypeScript)
- **数据库**: PostgreSQL + Prisma ORM
- **缓存**: Redis
- **认证**: JWT
- **文件存储**: 阿里云OSS
- **消息队列**: Redis Queue
- **API文档**: Swagger

### 前端技术栈
- **用户端**: Kotlin + Jetpack Compose + MVVM
- **商家端**: 微信小程序原生开发
- **管理后台**: Vue 3 + TypeScript + Element Plus
- **构建工具**: Webpack 5 + Vite

### 基础设施
- **容器化**: Docker + Docker Compose
- **CI/CD**: GitHub Actions / GitLab CI
- **监控**: Prometheus + Grafana
- **日志**: ELK Stack
- **部署**: Nginx + PM2

## 项目结构

```
TuanHuoBan/
├── backend/                 # 后端服务
│   ├── src/
│   │   ├── auth/          # 认证模块
│   │   ├── users/         # 用户管理
│   │   ├── merchants/     # 商家管理
│   │   ├── orders/        # 订单管理
│   │   ├── payments/      # 支付模块
│   │   ├── reviews/       # 评价系统
│   │   ├── recommendations/ # 推荐算法
│   │   └── uploads/       # 文件上传
│   ├── prisma/           # 数据库模型
│   ├── test/             # 测试文件
│   └── Dockerfile
├── admin/                # 管理后台
│   ├── src/
│   │   ├── views/        # 页面组件
│   │   ├── components/   # 公共组件
│   │   ├── api/          # API接口
│   │   └── utils/        # 工具函数
│   ├── public/
│   └── Dockerfile
├── user-android-app/     # Android用户端
│   ├── app/src/main/java/com/lai/chike/
│   │   ├── ui/           # UI组件
│   │   ├── data/         # 数据层
│   │   ├── domain/       # 业务逻辑
│   │   └── presentation/ # 展示层
│   └── build.gradle
├── merchant-weapp/       # 微信小程序商家端
│   ├── src/
│   │   ├── pages/        # 页面
│   │   ├── components/   # 组件
│   │   ├── utils/        # 工具函数
│   │   └── api/          # API接口
│   └── app.js
├── docs/                 # 项目文档
│   ├── API.md           # API文档
│   ├── DEPLOYMENT.md    # 部署文档
│   └── DEVELOPMENT.md    # 开发文档
├── scripts/             # 部署脚本
│   ├── deploy.sh
│   └── backup.sh
├── docker-compose.yml
├── docker-compose.prod.yml
└── README.md
```

## 快速开始

### 环境要求

- Node.js 18+
- Docker & Docker Compose
- PostgreSQL 15+
- Redis 7+
- Android Studio (Android开发)
- 微信开发者工具 (小程序开发)

### 本地开发

1. **克隆项目**
```bash
git clone https://github.com/your-org/tuanhuoban.git
cd tuanhuoban
```

2. **后端服务**
```bash
cd backend
npm install
cp .env.example .env
# 配置环境变量
npx prisma migrate dev
npx prisma generate
npm run start:dev
```

3. **管理后台**
```bash
cd admin
npm install
npm run dev
```

4. **Android应用**
```bash
cd user-android-app
# 使用Android Studio打开项目
# 配置local.properties
./gradlew assembleDebug
```

5. **微信小程序**
```bash
cd merchant-weapp
# 使用微信开发者工具打开项目
# 配置project.config.json
```

### Docker部署

```bash
# 开发环境
docker-compose up -d

# 生产环境
docker-compose -f docker-compose.prod.yml up -d
```

## 配置说明

### 环境变量

参考 `.env.example` 文件，配置以下关键参数：

```env
# 数据库
DATABASE_URL=postgresql://user:password@localhost:5432/laichike

# Redis
REDIS_URL=redis://localhost:6379

# JWT
JWT_SECRET=your_jwt_secret

# 微信小程序
WECHAT_APP_ID=your_wechat_app_id
WECHAT_APP_SECRET=your_wechat_app_secret

# 支付宝
ALIPAY_APP_ID=your_alipay_app_id
ALIPAY_PRIVATE_KEY=your_alipay_private_key

# 短信服务
SMS_ACCESS_KEY_ID=your_sms_access_key_id
SMS_ACCESS_KEY_SECRET=your_sms_access_key_secret

# OSS存储
OSS_ACCESS_KEY_ID=your_oss_access_key_id
OSS_ACCESS_KEY_SECRET=your_oss_access_key_secret
```

## API文档

详细的API文档请参考：[API.md](docs/API.md)

主要端点：
- 用户端API: `https://api.tuanhuoban.com/v1`
- 商家端API: `https://api.tuanhuoban.com/v1/merchant`
- 管理端API: `https://api.tuanhuoban.com/v1/admin`

## 部署指南

详细的部署文档请参考：[DEPLOYMENT.md](docs/DEPLOYMENT.md)

### 生产环境部署

```bash
# 1. 准备服务器
# 2. 安装Docker
# 3. 克隆代码
# 4. 配置环境变量
# 5. 启动服务
docker-compose -f docker-compose.prod.yml up -d
```

## 测试

### 运行测试

```bash
# 后端测试
cd backend
npm run test
npm run test:e2e

# 前端测试
cd admin
npm run test
```

### 测试覆盖率

```bash
# 后端
npm run test:cov

# 前端
npm run test:coverage
```

## 贡献指南

我们欢迎所有形式的贡献！请阅读以下指南：

### 开发流程

1. Fork 项目
2. 创建特性分支 (`git checkout -b feature/AmazingFeature`)
3. 提交更改 (`git commit -m 'Add some AmazingFeature'`)
4. 推送到分支 (`git push origin feature/AmazingFeature`)
5. 创建 Pull Request

### 代码规范

- 使用 ESLint + Prettier 格式化代码
- 遵循 TypeScript 最佳实践
- 编写单元测试
- 更新相关文档

### 提交规范

使用 [Conventional Commits](https://www.conventionalcommits.org/) 规范：

```
feat: 新功能
fix: 修复问题
docs: 文档更新
style: 代码格式调整
refactor: 代码重构
test: 测试相关
chore: 构建工具或辅助工具的变动
```

## 路线图

### v1.3.0 (计划中)
- [ ] 用户端iOS应用开发
- [ ] 直播功能集成
- [ ] 积分会员体系
- [ ] 多语言支持

### v1.2.0 (开发中)
- [ ] 智能客服系统
- [ ] 大数据分析平台
- [ ] 第三方商家入驻
- [ ] 营销活动系统

### v1.1.0 (已完成)
- [ ] 商家端小程序
- [ ] 订单实时追踪
- [ ] 优惠券系统
- [ ] 数据报表功能

## 许可证

本项目采用 MIT 许可证 - 查看 [LICENSE](LICENSE) 文件了解详情。

## 联系我们

- **官方网站**: https://www.tuanhuoban.com
- **技术博客**: https://blog.tuanhuoban.com
- **问题反馈**: https://github.com/tuanhuoban/issues
- **邮箱**: contact@tuanhuoban.com
- **电话**: 400-xxx-xxxx

## 致谢

感谢所有为这个项目做出贡献的开发者和用户！

特别感谢以下开源项目：
- [NestJS](https://nestjs.com/)
- [Vue.js](https://vuejs.org/)
- [Prisma](https://www.prisma.io/)
- [Element Plus](https://element-plus.org/)
- [Jetpack Compose](https://developer.android.com/jetpack/compose)

<div align="center">
  Made with ❤️ by TuanHuoBan Team
</div>