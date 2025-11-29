#!/bin/bash

# 来吃客项目自动部署脚本
# 用法: ./scripts/deploy.sh [staging|production]

set -e

# 颜色定义
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# 日志函数
log_info() {
    echo -e "${GREEN}[INFO]${NC} $1"
}

log_warn() {
    echo -e "${YELLOW}[WARN]${NC} $1"
}

log_error() {
    echo -e "${RED}[ERROR]${NC} $1"
}

# 检查参数
if [ $# -eq 0 ]; then
    log_warn "请指定部署环境: staging 或 production"
    exit 1
fi

ENVIRONMENT=$1
PROJECT_DIR="/opt/laichike"

if [ "$ENVIRONMENT" = "staging" ]; then
    COMPOSE_FILE="docker-compose.staging.yml"
    ENV_FILE=".env.staging"
    SERVICE_SUFFIX="-staging"
elif [ "$ENVIRONMENT" = "production" ]; then
    COMPOSE_FILE="docker-compose.prod.yml"
    ENV_FILE=".env.production"
    SERVICE_SUFFIX="-prod"
else
    log_error "无效的环境参数，请使用 staging 或 production"
    exit 1
fi

log_info "开始部署到 $ENVIRONMENT 环境..."

# 检查必要的文件
if [ ! -f "$ENV_FILE" ]; then
    log_error "环境配置文件 $ENV_FILE 不存在"
    exit 1
fi

if [ ! -f "$COMPOSE_FILE" ]; then
    log_error "Docker Compose文件 $COMPOSE_FILE 不存在"
    exit 1
fi

# 进入项目目录
cd $PROJECT_DIR

# 备份数据库
log_info "备份数据库..."
docker exec laichike-postgres$SERVICE_SUFFIX pg_dump -U laichike_user laichike > "backups/backup_$(date +%Y%m%d_%H%M%S).sql"

# 拉取最新代码
log_info "拉取最新代码..."
git pull origin main

# 构建镜像
log_info "构建Docker镜像..."
docker-compose -f $COMPOSE_FILE build --no-cache

# 停止旧服务
log_info "停止旧服务..."
docker-compose -f $COMPOSE_FILE down

# 启动新服务
log_info "启动新服务..."
docker-compose -f $COMPOSE_FILE up -d

# 等待服务启动
log_info "等待服务启动..."
sleep 30

# 运行数据库迁移
log_info "运行数据库迁移..."
docker exec laichike-backend$SERVICE_SUFFIX npx prisma migrate deploy

# 健康检查
log_info "执行健康检查..."
for i in {1..10}; do
    if curl -f http://localhost:3000/health > /dev/null 2>&1; then
        log_info "后端服务健康检查通过"
        break
    else
        log_warn "后端服务健康检查失败，重试 $i/10..."
        sleep 10
    fi
done

# 检查前端服务
if curl -f http://localhost:80 > /dev/null 2>&1; then
    log_info "前端服务健康检查通过"
else
    log_error "前端服务健康检查失败"
    exit 1
fi

# 清理旧镜像
log_info "清理旧Docker镜像..."
docker image prune -f

log_info "部署完成！"
log_info "前端地址: http://localhost"
log_info "后端地址: http://localhost:3000"

# 发送通知（可选）
# webhook_url="YOUR_WEBHOOK_URL"
# curl -X POST -H 'Content-type: application/json' \
#     --data '{"text":"来吃客项目已成功部署到 '$ENVIRONMENT' 环境"}' \
#     $webhook_url