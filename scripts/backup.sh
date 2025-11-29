#!/bin/bash

# 数据库备份脚本
# 用法: ./scripts/backup.sh [staging|production]

set -e

# 颜色定义
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m'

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
    log_warn "请指定环境: staging 或 production"
    exit 1
fi

ENVIRONMENT=$1
BACKUP_DIR="/opt/backups/laichike"

if [ "$ENVIRONMENT" = "staging" ]; then
    CONTAINER_NAME="laichike-postgres-staging"
    DB_NAME="laichike_staging"
elif [ "$ENVIRONMENT" = "production" ]; then
    CONTAINER_NAME="laichike-postgres-prod"
    DB_NAME="laichike"
else
    log_error "无效的环境参数"
    exit 1
fi

# 创建备份目录
mkdir -p $BACKUP_DIR

# 生成备份文件名
TIMESTAMP=$(date +%Y%m%d_%H%M%S)
BACKUP_FILE="$BACKUP_DIR/${DB_NAME}_backup_$TIMESTAMP.sql"

log_info "开始备份数据库: $DB_NAME"

# 执行备份
docker exec $CONTAINER_NAME pg_dump -U laichike_user -d $DB_NAME > $BACKUP_FILE

# 压缩备份文件
log_info "压缩备份文件..."
gzip $BACKUP_FILE

# 删除7天前的备份
log_info "清理旧备份文件..."
find $BACKUP_DIR -name "${DB_NAME}_backup_*.sql.gz" -mtime +7 -delete

log_info "备份完成: ${BACKUP_FILE}.gz"

# 验证备份文件
if [ -f "${BACKUP_FILE}.gz" ]; then
    SIZE=$(du -h "${BACKUP_FILE}.gz" | cut -f1)
    log_info "备份文件大小: $SIZE"
else
    log_error "备份文件创建失败"
    exit 1
fi

# 可选：上传到云存储
# aws s3 cp "${BACKUP_FILE}.gz" s3://your-backup-bucket/database/

log_info "备份任务完成"