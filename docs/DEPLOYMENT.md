# 来吃客项目部署文档

## 目录

1. [环境要求](#环境要求)
2. [快速开始](#快速开始)
3. [详细部署步骤](#详细部署步骤)
4. [配置说明](#配置说明)
5. [监控与日志](#监控与日志)
6. [故障排除](#故障排除)
7. [维护指南](#维护指南)

## 环境要求

### 服务器配置
- **CPU**: 4核心以上
- **内存**: 8GB以上
- **存储**: 100GB SSD以上
- **操作系统**: Ubuntu 20.04 LTS 或 CentOS 8
- **网络**: 公网IP，开放80、443、3000端口

### 软件要求
- Docker 20.10+
- Docker Compose 2.0+
- Git 2.30+
- Nginx (可选，用于负载均衡)

## 快速开始

### 1. 克隆项目
```bash
git clone https://github.com/your-org/laichike.git
cd laichike
```

### 2. 配置环境变量
```bash
cp .env.example .env
# 编辑 .env 文件，填入实际配置
vim .env
```

### 3. 启动服务
```bash
# 开发环境
docker-compose up -d

# 生产环境
docker-compose -f docker-compose.prod.yml up -d
```

### 4. 初始化数据库
```bash
# 进入后端容器
docker exec -it laichike-backend bash

# 运行迁移
npx prisma migrate deploy

# 生成种子数据（可选）
npm run seed
```

## 详细部署步骤

### 1. 服务器准备

#### 1.1 更新系统
```bash
# Ubuntu/Debian
sudo apt update && sudo apt upgrade -y

# CentOS/RHEL
sudo yum update -y
```

#### 1.2 安装Docker
```bash
# 安装Docker
curl -fsSL https://get.docker.com -o get-docker.sh
sudo sh get-docker.sh

# 启动Docker服务
sudo systemctl start docker
sudo systemctl enable docker

# 添加用户到docker组
sudo usermod -aG docker $USER
```

#### 1.3 安装Docker Compose
```bash
sudo curl -L "https://github.com/docker/compose/releases/download/v2.12.2/docker-compose-$(uname -s)-$(uname -m)" -o /usr/local/bin/docker-compose
sudo chmod +x /usr/local/bin/docker-compose
```

#### 1.4 配置防火墙
```bash
# Ubuntu (UFW)
sudo ufw allow 22/tcp
sudo ufw allow 80/tcp
sudo ufw allow 443/tcp
sudo ufw enable

# CentOS (firewalld)
sudo firewall-cmd --permanent --add-service=http
sudo firewall-cmd --permanent --add-service=https
sudo firewall-cmd --reload
```

### 2. 项目部署

#### 2.1 创建项目目录
```bash
sudo mkdir -p /opt/laichike
sudo chown $USER:$USER /opt/laichike
cd /opt/laichike
```

#### 2.2 克隆代码
```bash
git clone https://github.com/your-org/laichike.git .
```

#### 2.3 配置环境变量
```bash
# 生产环境配置
cp .env.example .env
```

编辑 `.env` 文件，配置以下关键参数：

```env
# 数据库密码（必须修改）
POSTGRES_PASSWORD=your_secure_postgres_password
REDIS_PASSWORD=your_secure_redis_password

# JWT密钥（必须修改，至少32位）
JWT_SECRET=your_jwt_secret_at_least_32_characters

# 微信小程序配置
WECHAT_APP_ID=your_wechat_mini_program_app_id
WECHAT_APP_SECRET=your_wechat_mini_program_app_secret
WECHAT_MCH_ID=your_wechat_pay_merchant_id
WECHAT_MCH_KEY=your_wechat_pay_merchant_key

# 支付宝配置
ALIPAY_APP_ID=your_alipay_app_id
ALIPAY_PRIVATE_KEY=your_alipay_private_key_content
ALIPAY_PUBLIC_KEY=your_alipay_public_key_content

# 短信服务配置
SMS_ACCESS_KEY_ID=your_aliyun_sms_access_key_id
SMS_ACCESS_KEY_SECRET=your_aliyun_sms_access_key_secret
SMS_SIGN_NAME=来吃客
SMS_TEMPLATE_CODE=SMS_123456789

# OSS存储配置
OSS_REGION=oss-cn-hangzhou
OSS_BUCKET=your_oss_bucket_name
OSS_ACCESS_KEY_ID=your_aliyun_oss_access_key_id
OSS_ACCESS_KEY_SECRET=your_aliyun_oss_access_key_secret
```

#### 2.4 启动服务
```bash
# 使用生产配置启动
docker-compose -f docker-compose.prod.yml up -d
```

#### 2.5 验证服务状态
```bash
# 查看所有容器状态
docker-compose -f docker-compose.prod.yml ps

# 查看服务日志
docker-compose -f docker-compose.prod.yml logs -f

# 检查健康状态
curl http://localhost:3000/health
curl http://localhost
```

## 配置说明

### 数据库配置

#### PostgreSQL
- 默认端口：5432
- 默认数据库：laichike
- 默认用户：laichike_user

#### 数据库迁移
```bash
# 创建新迁移
npx prisma migrate dev --name migration_name

# 部署迁移到生产环境
npx prisma migrate deploy

# 生成Prisma客户端
npx prisma generate
```

#### 数据库备份
```bash
# 使用备份脚本
./scripts/backup.sh production

# 手动备份
docker exec laichike-postgres-prod pg_dump -U laichike_user laichike > backup.sql
```

### Redis配置

#### Redis持久化
Redis配置已开启AOF持久化，数据文件存储在Docker卷中。

#### Redis连接
```bash
# 测试连接
docker exec -it laichike-redis-prod redis-cli
AUTH your_redis_password
ping
```

### Nginx配置

#### HTTPS配置（推荐）
1. 获取SSL证书（Let's Encrypt示例）：
```bash
sudo apt install certbot
sudo certbot certonly --standalone -d yourdomain.com
```

2. 更新Nginx配置，添加SSL：
```nginx
server {
    listen 443 ssl http2;
    server_name yourdomain.com;

    ssl_certificate /etc/letsencrypt/live/yourdomain.com/fullchain.pem;
    ssl_certificate_key /etc/letsencrypt/live/yourdomain.com/privkey.pem;

    # 其他配置...
}
```

#### 负载均衡配置
如果需要多实例部署，配置upstream：
```nginx
upstream backend {
    server backend1:3000;
    server backend2:3000;
    server backend3:3000;
}
```

## 监控与日志

### 日志管理

#### 查看应用日志
```bash
# 查看后端日志
docker-compose logs -f backend

# 查看管理后台日志
docker-compose logs -f admin

# 查看数据库日志
docker-compose logs -f postgres
```

#### 日志轮转
```bash
# 配置logrotate
sudo vim /etc/logrotate.d/laichike

# 内容：
/opt/laichike/logs/*.log {
    daily
    missingok
    rotate 30
    compress
    delaycompress
    notifempty
    create 644 root root
}
```

### 性能监控

#### 基础监控
```bash
# 查看容器资源使用
docker stats

# 查看系统资源
htop
iostat -x 1
```

#### 高级监控（Prometheus + Grafana）
1. 部署Prometheus
2. 配置Grafana仪表板
3. 设置告警规则

### 健康检查

#### 应用健康检查端点
- 后端：`GET /health`
- 数据库：通过应用层检查
- Redis：通过应用层检查

#### 自动健康检查脚本
```bash
#!/bin/bash
# health_check.sh
if ! curl -f http://localhost:3000/health; then
    echo "Backend service is down"
    # 发送告警
fi

if ! curl -f http://localhost; then
    echo "Frontend service is down"
    # 发送告警
fi
```

## 故障排除

### 常见问题

#### 1. 服务无法启动
```bash
# 检查端口占用
sudo netstat -tlnp | grep :3000

# 检查Docker日志
docker logs container_name

# 重启服务
docker-compose restart service_name
```

#### 2. 数据库连接失败
```bash
# 检查数据库状态
docker exec laichike-postgres pg_isready -U laichike_user

# 检查连接字符串
echo $DATABASE_URL

# 重置数据库连接池
docker-compose restart backend
```

#### 3. Redis连接超时
```bash
# 检查Redis状态
docker exec laichike-redis redis-cli ping

# 清理Redis缓存
docker exec laichike-redis redis-cli FLUSHALL
```

#### 4. 文件上传失败
```bash
# 检查上传目录权限
ls -la ./backend/uploads

# 修复权限
sudo chown -R 1001:1001 ./backend/uploads
sudo chmod -R 755 ./backend/uploads
```

#### 5. 内存不足
```bash
# 检查内存使用
free -h
docker stats

# 增加swap空间
sudo fallocate -l 2G /swapfile
sudo chmod 600 /swapfile
sudo mkswap /swapfile
sudo swapon /swapfile
```

### 性能优化

#### 1. 数据库优化
```sql
-- 添加索引
CREATE INDEX idx_merchant_location ON merchants USING gist (location);
CREATE INDEX idx_order_status ON orders(status);
CREATE INDEX idx_order_created_at ON orders(created_at);

-- 分析查询性能
EXPLAIN ANALYZE SELECT * FROM orders WHERE status = 'pending';
```

#### 2. Redis优化
```bash
# 配置Redis最大内存
vim redis.conf
maxmemory 1gb
maxmemory-policy allkeys-lru
```

#### 3. Nginx优化
```nginx
# 开启gzip压缩
gzip on;
gzip_comp_level 6;
gzip_types text/plain text/css application/json;

# 配置缓存
location ~* \.(js|css|png|jpg|jpeg|gif|ico)$ {
    expires 1y;
    add_header Cache-Control "public, immutable";
}
```

## 维护指南

### 日常维护

#### 1. 定期备份
```bash
# 添加到crontab
crontab -e

# 每天凌晨2点备份数据库
0 2 * * * /opt/laichike/scripts/backup.sh production

# 每周日凌晨3点备份上传文件
0 3 * * 0 tar -czf /opt/backups/uploads_$(date +\%Y\%m\%d).tar.gz /opt/laichike/uploads
```

#### 2. 清理日志
```bash
# 清理Docker日志
sudo docker system prune -f

# 清理应用日志
find /opt/laichike/logs -name "*.log" -mtime +30 -delete
```

#### 3. 更新依赖
```bash
# 更新后端依赖
cd backend
npm update
npm audit fix

# 重新构建镜像
docker-compose build --no-cache backend
docker-compose up -d backend
```

### 版本发布

#### 1. 发布流程
```bash
# 1. 拉取最新代码
git pull origin main

# 2. 构建新镜像
docker-compose -f docker-compose.prod.yml build

# 3. 停止旧服务
docker-compose -f docker-compose.prod.yml down

# 4. 启动新服务
docker-compose -f docker-compose.prod.yml up -d

# 5. 运行迁移
docker exec laichike-backend-prod npx prisma migrate deploy
```

#### 2. 回滚流程
```bash
# 1. 切换到上一个版本
git checkout previous_tag

# 2. 重新构建和部署
./scripts/deploy.sh production

# 3. 如需要，回滚数据库
docker exec laichike-postgres-prod psql -U laichike_user -d laichike < rollback.sql
```

### 安全加固

#### 1. 定期更新
```bash
# 更新系统
sudo apt update && sudo apt upgrade -y

# 更新Docker镜像
docker-compose pull
docker-compose up -d
```

#### 2. 安全扫描
```bash
# 扫描漏洞
docker run --rm -v /var/run/docker.sock:/var/run/docker.sock \
  aquasec/trivy image laichike-backend:latest
```

#### 3. 访问控制
```bash
# 限制SSH访问
sudo vim /etc/ssh/sshd_config
# 添加：
# AllowUsers specific_user
# PasswordAuthentication no

# 重启SSH服务
sudo systemctl restart ssh
```

## 联系支持

如果在部署过程中遇到问题，请：

1. 查看本文档的故障排除部分
2. 检查项目GitHub Issues
3. 联系技术支持团队
   - 邮箱：support@laichike.com
   - 电话：400-xxx-xxxx

---

**注意**：在生产环境中，请务必修改所有默认密码和密钥！