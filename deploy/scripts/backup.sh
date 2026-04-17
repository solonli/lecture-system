#!/bin/bash
# ============================================
# Lecture System 备份脚本
# ============================================

set -e

# 颜色定义
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m'

# 配置
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_DIR="$(cd "$SCRIPT_DIR/../.." && pwd)"
BACKUP_DIR="${BACKUP_DIR:-$PROJECT_DIR/backups}"
RETENTION_DAYS="${BACKUP_RETENTION_DAYS:-30}"
TIMESTAMP=$(date +%Y%m%d_%H%M%S)
BACKUP_SUBDIR="$BACKUP_DIR/$TIMESTAMP"

# 加载 .env 文件
if [ -f "$PROJECT_DIR/.env" ]; then
    source "$PROJECT_DIR/.env"
fi

MYSQL_ROOT_PASSWORD="${MYSQL_ROOT_PASSWORD:-lecture_root_2024}"
MINIO_ROOT_USER="${MINIO_ROOT_USER:-lecture_minio}"
MINIO_ROOT_PASSWORD="${MINIO_ROOT_PASSWORD:-lecture_minio_2024}"

echo -e "${BLUE}============================================${NC}"
echo -e "${BLUE}  Lecture System 备份脚本${NC}"
echo -e "${BLUE}  备份时间: $(date '+%Y-%m-%d %H:%M:%S')${NC}"
echo -e "${BLUE}============================================${NC}"
echo ""

# ---------- 创建备份目录 ----------
mkdir -p "$BACKUP_SUBDIR/mysql"
mkdir -p "$BACKUP_SUBDIR/minio"

echo -e "${YELLOW}[1/4] 备份 MySQL 数据...${NC}"

# 检查 MySQL 容器是否运行
if docker ps --format '{{.Names}}' | grep -q 'lecture-mysql'; then
    # 获取所有数据库列表
    DATABASES=$(docker exec lecture-mysql mysql -uroot -p"$MYSQL_ROOT_PASSWORD" -e "SHOW DATABASES;" 2>/dev/null | grep -Ev "(Database|information_schema|performance_schema|mysql|sys)")

    for DB in $DATABASES; do
        echo -e "  备份数据库: $DB"
        docker exec lecture-mysql mysqldump -uroot -p"$MYSQL_ROOT_PASSWORD" \
            --single-transaction \
            --routines \
            --triggers \
            --databases "$DB" 2>/dev/null > "$BACKUP_SUBDIR/mysql/${DB}.sql"

        if [ $? -eq 0 ]; then
            echo -e "  ${GREEN}$DB 备份成功${NC}"
        else
            echo -e "  ${RED}$DB 备份失败${NC}"
        fi
    done
else
    echo -e "${RED}  MySQL 容器未运行，跳过 MySQL 备份${NC}"
fi

echo -e "${YELLOW}[2/4] 备份 MinIO 文件...${NC}"

# 检查 MinIO 容器是否运行
if docker ps --format '{{.Names}}' | grep -q 'lecture-minio'; then
    # 使用 mc 客户端备份（如果可用）
    if command -v mc &> /dev/null; then
        mc alias set lecture-backup http://localhost:9000 "$MINIO_ROOT_USER" "$MINIO_ROOT_PASSWORD" 2>/dev/null || true
        BUCKETS=$(mc ls lecture-backup --json 2>/dev/null | grep -o '"key":"[^"]*"' | sed 's/"key":"//;s/"//' | sed 's/\/$//')

        for BUCKET in $BUCKETS; do
            echo -e "  备份存储桶: $BUCKET"
            mc mirror lecture-backup/"$BUCKET" "$BACKUP_SUBDIR/minio/$BUCKET" --overwrite 2>/dev/null || true
        done
    else
        # 直接从容器复制数据
        echo -e "  ${YELLOW}mc 客户端未安装，使用容器复制方式${NC}"
        docker cp lecture-minio:/data "$BACKUP_SUBDIR/minio/data" 2>/dev/null || true
    fi
    echo -e "  ${GREEN}MinIO 备份完成${NC}"
else
    echo -e "${RED}  MinIO 容器未运行，跳过 MinIO 备份${NC}"
fi

echo -e "${YELLOW}[3/4] 压缩备份文件...${NC}"

cd "$BACKUP_DIR"
tar -czf "lecture_backup_${TIMESTAMP}.tar.gz" "$TIMESTAMP" 2>/dev/null
rm -rf "$TIMESTAMP"

if [ -f "lecture_backup_${TIMESTAMP}.tar.gz" ]; then
    BACKUP_SIZE=$(du -h "lecture_backup_${TIMESTAMP}.tar.gz" | cut -f1)
    echo -e "  ${GREEN}压缩完成: lecture_backup_${TIMESTAMP}.tar.gz ($BACKUP_SIZE)${NC}"
else
    echo -e "  ${RED}压缩失败${NC}"
fi

echo -e "${YELLOW}[4/4] 清理过期备份...${NC}"

CLEANED=0
if [ "$RETENTION_DAYS" -gt 0 ]; then
    # 删除超过保留天数的备份
    find "$BACKUP_DIR" -name "lecture_backup_*.tar.gz" -type f -mtime +$RETENTION_DAYS -delete 2>/dev/null && CLEANED=1 || true
fi

if [ "$CLEANED" -eq 1 ]; then
    echo -e "  ${GREEN}已清理超过 ${RETENTION_DAYS} 天的备份${NC}"
else
    echo -e "  无需清理过期备份"
fi

# ---------- 备份摘要 ----------
echo ""
echo -e "${BLUE}============================================${NC}"
echo -e "${BLUE}  备份摘要${NC}"
echo -e "${BLUE}============================================${NC}"
echo ""
echo -e "  备份目录:   $BACKUP_DIR"
echo -e "  备份文件:   lecture_backup_${TIMESTAMP}.tar.gz"
echo -e "  保留天数:   $RETENTION_DAYS 天"
echo ""
echo -e "${GREEN}备份完成!${NC}"
