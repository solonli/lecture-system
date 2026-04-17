#!/bin/bash
# ============================================
# Lecture System 部署脚本
# ============================================

set -e

# 颜色定义
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# 脚本所在目录
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_DIR="$(cd "$SCRIPT_DIR/../.." && pwd)"

echo -e "${BLUE}============================================${NC}"
echo -e "${BLUE}  Lecture System 部署脚本${NC}"
echo -e "${BLUE}============================================${NC}"
echo ""

# ---------- 1. 检查 Docker ----------
echo -e "${YELLOW}[1/7] 检查 Docker 环境...${NC}"

if ! command -v docker &> /dev/null; then
    echo -e "${RED}错误: Docker 未安装，请先安装 Docker${NC}"
    echo "安装指南: https://docs.docker.com/get-docker/"
    exit 1
fi
echo -e "${GREEN}  Docker 版本: $(docker --version)${NC}"

if ! docker compose version &> /dev/null && ! docker-compose --version &> /dev/null; then
    echo -e "${RED}错误: Docker Compose 未安装${NC}"
    echo "安装指南: https://docs.docker.com/compose/install/"
    exit 1
fi
if docker compose version &> /dev/null; then
    echo -e "${GREEN}  Docker Compose 版本: $(docker compose version)${NC}"
    COMPOSE_CMD="docker compose"
else
    echo -e "${GREEN}  Docker Compose 版本: $(docker-compose --version)${NC}"
    COMPOSE_CMD="docker-compose"
fi

# ---------- 2. 检查 Docker 服务 ----------
echo -e "${YELLOW}[2/7] 检查 Docker 服务状态...${NC}"

if ! docker info &> /dev/null; then
    echo -e "${RED}错误: Docker 服务未运行，请先启动 Docker${NC}"
    exit 1
fi
echo -e "${GREEN}  Docker 服务运行正常${NC}"

# ---------- 3. 创建必要目录 ----------
echo -e "${YELLOW}[3/7] 创建必要目录...${NC}"

mkdir -p "$PROJECT_DIR/deploy/nginx/ssl"
mkdir -p "$PROJECT_DIR/backups"
mkdir -p "$PROJECT_DIR/backend/sql"

echo -e "${GREEN}  目录创建完成${NC}"

# ---------- 4. 处理环境变量 ----------
echo -e "${YELLOW}[4/7] 检查环境变量配置...${NC}"

if [ ! -f "$PROJECT_DIR/.env" ]; then
    if [ -f "$PROJECT_DIR/.env.example" ]; then
        cp "$PROJECT_DIR/.env.example" "$PROJECT_DIR/.env"
        echo -e "${GREEN}  已从 .env.example 创建 .env 文件${NC}"
        echo -e "${YELLOW}  请根据实际环境修改 .env 文件中的配置${NC}"
    else
        echo -e "${YELLOW}  警告: .env.example 文件不存在，跳过环境变量配置${NC}"
    fi
else
    echo -e "${GREEN}  .env 文件已存在${NC}"
fi

# ---------- 5. 构建镜像 ----------
echo -e "${YELLOW}[5/7] 构建 Docker 镜像...${NC}"

cd "$PROJECT_DIR"
$COMPOSE_CMD build --parallel

echo -e "${GREEN}  镜像构建完成${NC}"

# ---------- 6. 启动服务 ----------
echo -e "${YELLOW}[6/7] 启动服务...${NC}"

$COMPOSE_CMD up -d

echo -e "${GREEN}  服务启动完成${NC}"

# ---------- 7. 健康检查 ----------
echo -e "${YELLOW}[7/7] 健康检查...${NC}"

check_service() {
    local service_name=$1
    local max_retries=30
    local retry=0
    local interval=5

    while [ $retry -lt $max_retries ]; do
        local status=$(docker inspect --format='{{.State.Health.Status}}' "$service_name" 2>/dev/null || echo "unknown")
        if [ "$status" = "healthy" ]; then
            echo -e "${GREEN}  $service_name: 健康${NC}"
            return 0
        elif [ "$status" = "unhealthy" ]; then
            echo -e "${RED}  $service_name: 不健康${NC}"
            return 1
        fi
        retry=$((retry + 1))
        sleep $interval
    done

    echo -e "${YELLOW}  $service_name: 等待超时（可能仍在启动中）${NC}"
    return 0
}

echo "  等待基础服务启动..."
check_service "lecture-mysql"
check_service "lecture-redis"
check_service "lecture-rabbitmq"
check_service "lecture-es"
check_service "lecture-minio"

# ---------- 显示服务状态 ----------
echo ""
echo -e "${BLUE}============================================${NC}"
echo -e "${BLUE}  服务状态${NC}"
echo -e "${BLUE}============================================${NC}"
echo ""

$COMPOSE_CMD ps

echo ""
echo -e "${BLUE}============================================${NC}"
echo -e "${BLUE}  服务访问地址${NC}"
echo -e "${BLUE}============================================${NC}"
echo ""
echo -e "  管理后台:       ${GREEN}http://localhost${NC}"
echo -e "  API 网关:       ${GREEN}http://localhost:8080${NC}"
echo -e "  Nacos 控制台:   ${GREEN}http://localhost:8848/nacos${NC} (nacos/nacos)"
echo -e "  RabbitMQ 管理:  ${GREEN}http://localhost:15672${NC} (lecture/lecture_rabbitmq_2024)"
echo -e "  MinIO 控制台:   ${GREEN}http://localhost:9001${NC} (lecture_minio/lecture_minio_2024)"
echo -e "  Elasticsearch:  ${GREEN}http://localhost:9200${NC}"
echo ""
echo -e "${GREEN}部署完成!${NC}"
