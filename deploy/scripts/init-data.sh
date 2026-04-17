#!/bin/bash
# ============================================
# Lecture System 初始化数据脚本
# ============================================

set -e

# 颜色定义
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m'

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_DIR="$(cd "$SCRIPT_DIR/../.." && pwd)"

# 加载 .env 文件
if [ -f "$PROJECT_DIR/.env" ]; then
    source "$PROJECT_DIR/.env"
fi

MYSQL_ROOT_PASSWORD="${MYSQL_ROOT_PASSWORD:-lecture_root_2024}"
MYSQL_DATABASE="${MYSQL_DATABASE:-lecture_system}"
MINIO_ROOT_USER="${MINIO_ROOT_USER:-lecture_minio}"
MINIO_ROOT_PASSWORD="${MINIO_ROOT_PASSWORD:-lecture_minio_2024}"

echo -e "${BLUE}============================================${NC}"
echo -e "${BLUE}  Lecture System 数据初始化${NC}"
echo -e "${BLUE}============================================${NC}"
echo ""

# ---------- 等待 MySQL 就绪 ----------
echo -e "${YELLOW}[1/5] 等待 MySQL 就绪...${NC}"

MAX_RETRIES=30
RETRY=0
while [ $RETRY -lt $MAX_RETRIES ]; do
    if docker exec lecture-mysql mysqladmin ping -h localhost -uroot -p"$MYSQL_ROOT_PASSWORD" &> /dev/null; then
        echo -e "${GREEN}  MySQL 已就绪${NC}"
        break
    fi
    RETRY=$((RETRY + 1))
    echo -e "  等待 MySQL 启动... ($RETRY/$MAX_RETRIES)"
    sleep 3
done

if [ $RETRY -ge $MAX_RETRIES ]; then
    echo -e "${RED}  MySQL 启动超时${NC}"
    exit 1
fi

# ---------- 创建 Nacos 配置数据库 ----------
echo -e "${YELLOW}[2/5] 创建 Nacos 配置数据库...${NC}"

docker exec lecture-mysql mysql -uroot -p"$MYSQL_ROOT_PASSWORD" -e "
CREATE DATABASE IF NOT EXISTS nacos_config CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
" 2>/dev/null

echo -e "${GREEN}  Nacos 配置数据库创建完成${NC}"

# ---------- 执行初始化 SQL ----------
echo -e "${YELLOW}[3/5] 执行初始化 SQL...${NC}"

if [ -f "$PROJECT_DIR/backend/sql/init.sql" ]; then
    docker exec -i lecture-mysql mysql -uroot -p"$MYSQL_ROOT_PASSWORD" "$MYSQL_DATABASE" < "$PROJECT_DIR/backend/sql/init.sql" 2>/dev/null
    echo -e "${GREEN}  初始化 SQL 执行完成${NC}"
else
    echo -e "${YELLOW}  警告: backend/sql/init.sql 文件不存在，跳过 SQL 初始化${NC}"
fi

# ---------- 初始化 MinIO 存储桶 ----------
echo -e "${YELLOW}[4/5] 初始化 MinIO 存储桶...${NC}"

if docker ps --format '{{.Names}}' | grep -q 'lecture-minio'; then
    # 等待 MinIO 就绪
    MAX_RETRIES=30
    RETRY=0
    while [ $RETRY -lt $MAX_RETRIES ]; do
        if docker exec lecture-minio curl -sf http://localhost:9000/minio/health/live &> /dev/null; then
            break
        fi
        RETRY=$((RETRY + 1))
        sleep 2
    done

    # 创建必要的存储桶
    for BUCKET in lecture-avatars lecture-files lecture-videos lecture-attachments; do
        docker exec lecture-minio mc alias set local http://localhost:9000 "$MINIO_ROOT_USER" "$MINIO_ROOT_PASSWORD" 2>/dev/null || true
        docker exec lecture-minio mc mb "local/$BUCKET" --ignore-existing 2>/dev/null || true
        docker exec lecture-minio mc anonymous set download "local/$BUCKET" 2>/dev/null || true
        echo -e "  ${GREEN}存储桶 $BUCKET 创建完成${NC}"
    done
else
    echo -e "${YELLOW}  MinIO 容器未运行，跳过存储桶初始化${NC}"
fi

# ---------- 等待 Nacos 就绪并注册配置 ----------
echo -e "${YELLOW}[5/5] 等待 Nacos 就绪...${NC}"

MAX_RETRIES=60
RETRY=0
while [ $RETRY -lt $MAX_RETRIES ]; do
    if curl -sf http://localhost:8848/nacos/v1/ns/service/list?pageNo=1&pageSize=1 &> /dev/null; then
        echo -e "${GREEN}  Nacos 已就绪${NC}"
        break
    fi
    RETRY=$((RETRY + 1))
    sleep 3
done

if [ $RETRY -ge $MAX_RETRIES ]; then
    echo -e "${YELLOW}  Nacos 启动超时，请稍后手动检查${NC}"
else
    echo -e "${GREEN}  Nacos 控制台: http://localhost:8848/nacos (nacos/nacos)${NC}"
fi

# ---------- 完成 ----------
echo ""
echo -e "${BLUE}============================================${NC}"
echo -e "${BLUE}  初始化完成${NC}"
echo -e "${BLUE}============================================${NC}"
echo ""
echo -e "  MySQL 数据库:   ${GREEN}$MYSQL_DATABASE${NC}"
echo -e "  Nacos 配置库:   ${GREEN}nacos_config${NC}"
echo -e "  MinIO 存储桶:   ${GREEN}lecture-avatars, lecture-files, lecture-videos, lecture-attachments${NC}"
echo ""
echo -e "${GREEN}数据初始化完成!${NC}"
