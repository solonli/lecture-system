# 讲座管理系统 — 部署指南

## 1. 环境要求

### 1.1 硬件要求

| 项目 | 最低配置 | 推荐配置 |
|------|---------|---------|
| CPU | 4 核 | 8 核 |
| 内存 | 8 GB | 16 GB |
| 磁盘 | 50 GB SSD | 100 GB SSD |

> **说明：** 生产环境部署时，由于需要同时运行 MySQL、Redis、Nacos、RabbitMQ、Elasticsearch、MinIO 以及 9 个微服务容器，建议使用推荐配置以确保系统稳定运行。开发环境可适当降低要求，仅启动所需的基础设施服务即可。

### 1.2 软件要求

| 软件 | 版本要求 | 说明 |
|------|---------|------|
| Docker | >= 20.10 | 容器运行环境 |
| Docker Compose | >= 2.0 | 容器编排工具 |
| JDK | 17 | 后端编译运行（本地开发） |
| Node.js | >= 18 | 前端编译运行（本地开发） |
| Maven | >= 3.8 | 后端构建工具（本地开发） |
| MySQL | 8.0 | 数据库（可选，Docker 已包含） |
| Redis | >= 7.0 | 缓存（可选，Docker 已包含） |

> **说明：** 若使用 Docker 一键部署，只需安装 Docker 和 Docker Compose，其余中间件均由容器自动拉取运行。本地开发模式下才需要手动安装 JDK、Node.js、Maven 等工具。

### 1.3 操作系统

- **Linux：** Ubuntu 20.04+ / CentOS 7+ / Debian 11+
- **macOS：** 12+ (Monterey 及以上)
- **Windows：** 10+ (需启用 WSL2)

> **推荐：** 生产环境建议使用 Ubuntu 22.04 LTS。

---

## 2. 快速开始（Docker 一键部署）

本章介绍通过 Docker Compose 一键启动全部服务（包括基础设施、微服务后端、管理后台前端）的完整流程。

### 2.1 安装 Docker

#### Ubuntu / Debian

```bash
# 卸载旧版本（如有）
sudo apt-get remove docker docker-engine docker.io containerd runc 2>/dev/null || true

# 安装依赖
sudo apt-get update
sudo apt-get install -y ca-certificates curl gnupg lsb-release

# 添加 Docker 官方 GPG 密钥
sudo install -m 0755 -d /etc/apt/keyrings
curl -fsSL https://download.docker.com/linux/ubuntu/gpg | sudo gpg --dearmor -o /etc/apt/keyrings/docker.gpg
sudo chmod a+r /etc/apt/keyrings/docker.gpg

# 添加 Docker 软件源
echo \
  "deb [arch=$(dpkg --print-architecture) signed-by=/etc/apt/keyrings/docker.gpg] https://download.docker.com/linux/ubuntu \
  $(lsb_release -cs) stable" | sudo tee /etc/apt/sources.list.d/docker.list > /dev/null

# 安装 Docker Engine 和 Docker Compose
sudo apt-get update
sudo apt-get install -y docker-ce docker-ce-cli containerd.io docker-buildx-plugin docker-compose-plugin

# 将当前用户加入 docker 组（免 sudo）
sudo usermod -aG docker $USER
newgrp docker

# 验证安装
docker --version
docker compose version
```

#### CentOS / RHEL

```bash
# 卸载旧版本（如有）
sudo yum remove docker docker-client docker-client-latest docker-common \
    docker-latest docker-latest-logrotate docker-logrotate docker-engine 2>/dev/null || true

# 安装依赖
sudo yum install -y yum-utils

# 添加 Docker 软件源
sudo yum-config-manager --add-repo https://download.docker.com/linux/centos/docker-ce.repo

# 安装 Docker Engine 和 Docker Compose
sudo yum install -y docker-ce docker-ce-cli containerd.io docker-buildx-plugin docker-compose-plugin

# 启动 Docker 并设置开机自启
sudo systemctl start docker
sudo systemctl enable docker

# 将当前用户加入 docker 组（免 sudo）
sudo usermod -aG docker $USER
newgrp docker

# 验证安装
docker --version
docker compose version
```

#### macOS

```bash
# 使用 Homebrew 安装
brew install --cask docker

# 启动 Docker Desktop 应用（首次安装后需手动打开）
open -a Docker

# 验证安装
docker --version
docker compose version
```

> 也可从 [Docker Desktop for Mac](https://www.docker.com/products/docker-desktop/) 下载安装包直接安装。

#### Windows (WSL2)

```powershell
# 1. 启用 WSL2（以管理员身份运行 PowerShell）
wsl --install

# 2. 重启电脑后，从 Microsoft Store 安装 Ubuntu

# 3. 在 WSL2 Ubuntu 终端中安装 Docker
sudo apt-get update
sudo apt-get install -y ca-certificates curl gnupg lsb-release
sudo install -m 0755 -d /etc/apt/keyrings
curl -fsSL https://download.docker.com/linux/ubuntu/gpg | sudo gpg --dearmor -o /etc/apt/keyrings/docker.gpg
sudo chmod a+r /etc/apt/keyrings/docker.gpg
echo "deb [arch=$(dpkg --print-architecture) signed-by=/etc/apt/keyrings/docker.gpg] https://download.docker.com/linux/ubuntu $(lsb_release -cs) stable" | sudo tee /etc/apt/sources.list.d/docker.list > /dev/null
sudo apt-get update
sudo apt-get install -y docker-ce docker-ce-cli containerd.io docker-buildx-plugin docker-compose-plugin

# 4. 启动 Docker 服务
sudo service docker start
sudo usermod -aG docker $USER

# 验证安装
docker --version
docker compose version
```

> 也可在 Windows 上直接安装 [Docker Desktop for Windows](https://www.docker.com/products/docker-desktop/)，它会自动配置 WSL2 集成。

### 2.2 克隆项目

```bash
git clone <repository-url> lecture-system
cd lecture-system
```

### 2.3 配置环境变量

项目根目录提供了 `.env.example` 模板文件，复制并修改为实际配置：

```bash
cp .env.example .env
```

使用文本编辑器打开 `.env` 文件，根据实际环境修改以下配置项：

#### MySQL 配置

| 变量名 | 默认值 | 说明 |
|--------|--------|------|
| `MYSQL_ROOT_PASSWORD` | `lecture_root_2024` | MySQL root 用户密码，**生产环境务必修改** |
| `MYSQL_DATABASE` | `lecture_system` | 业务数据库名称 |
| `MYSQL_PORT` | `3306` | MySQL 对外映射端口 |

#### Redis 配置

| 变量名 | 默认值 | 说明 |
|--------|--------|------|
| `REDIS_PASSWORD` | `lecture_redis_2024` | Redis 访问密码，**生产环境务必修改** |
| `REDIS_PORT` | `6379` | Redis 对外映射端口 |

#### Nacos 配置

| 变量名 | 默认值 | 说明 |
|--------|--------|------|
| `NACOS_MODE` | `standalone` | 运行模式，单机用 `standalone`，集群用 `cluster` |
| `NACOS_PORT` | `8848` | Nacos 对外映射端口 |

#### RabbitMQ 配置

| 变量名 | 默认值 | 说明 |
|--------|--------|------|
| `RABBITMQ_USER` | `lecture` | RabbitMQ 管理用户名 |
| `RABBITMQ_PASSWORD` | `lecture_rabbitmq_2024` | RabbitMQ 管理密码，**生产环境务必修改** |
| `RABBITMQ_PORT` | `5672` | AMQP 协议端口 |
| `RABBITMQ_MANAGEMENT_PORT` | `15672` | Web 管理界面端口 |

#### Elasticsearch 配置

| 变量名 | 默认值 | 说明 |
|--------|--------|------|
| `ES_PORT` | `9200` | Elasticsearch 对外映射端口 |
| `ES_JAVA_OPTS` | `-Xms512m -Xmx512m` | JVM 内存参数，生产环境建议调大 |

#### MinIO 配置

| 变量名 | 默认值 | 说明 |
|--------|--------|------|
| `MINIO_ROOT_USER` | `lecture_minio` | MinIO 管理用户名 |
| `MINIO_ROOT_PASSWORD` | `lecture_minio_2024` | MinIO 管理密码，**生产环境务必修改** |
| `MINIO_API_PORT` | `9000` | S3 API 端口 |
| `MINIO_CONSOLE_PORT` | `9001` | Web 控制台端口 |

#### 网关与前端配置

| 变量名 | 默认值 | 说明 |
|--------|--------|------|
| `GATEWAY_PORT` | `8080` | API 网关对外端口 |
| `ADMIN_WEB_PORT` | `80` | 管理后台 Nginx 端口 |

#### Nginx 与域名配置

| 变量名 | 默认值 | 说明 |
|--------|--------|------|
| `NGINX_HTTP_PORT` | `80` | Nginx HTTP 端口 |
| `NGINX_HTTPS_PORT` | `443` | Nginx HTTPS 端口 |
| `NGINX_SSL_CERT_PATH` | `./deploy/nginx/ssl/server.crt` | SSL 证书路径 |
| `NGINX_SSL_KEY_PATH` | `./deploy/nginx/ssl/server.key` | SSL 私钥路径 |
| `DOMAIN` | `your-domain.com` | 服务器域名，**生产环境需修改** |

#### 备份配置

| 变量名 | 默认值 | 说明 |
|--------|--------|------|
| `BACKUP_DIR` | `./backups` | 备份文件存储目录 |
| `BACKUP_RETENTION_DAYS` | `30` | 备份保留天数 |

#### JVM 配置

| 变量名 | 默认值 | 说明 |
|--------|--------|------|
| `JAVA_OPTS` | `-Xms256m -Xmx512m` | 各微服务的 JVM 内存参数，生产环境建议调大 |

### 2.4 一键启动

#### 方式一：使用部署脚本（推荐）

部署脚本会自动检查环境、创建目录、构建镜像、启动服务并执行健康检查：

```bash
bash deploy/scripts/deploy.sh
```

#### 方式二：手动执行 Docker Compose 命令

```bash
# 构建并启动所有服务（中间件 + 后端微服务 + 前端）
docker compose up -d

# 查看服务状态
docker compose ps

# 查看所有服务日志（实时跟踪）
docker compose logs -f

# 查看指定服务日志
docker compose logs -f gateway
docker compose logs -f mysql
docker compose logs -f auth
```

> **首次启动说明：** 首次运行会自动拉取基础镜像并构建项目镜像，后端构建过程可能需要 5-15 分钟（取决于网络速度），请耐心等待。

### 2.5 初始化数据

服务启动完成后，执行初始化脚本完成以下操作：

1. 等待 MySQL 就绪
2. 创建 Nacos 配置数据库（`nacos_config`）
3. 导入业务初始化 SQL
4. 创建 MinIO 存储桶（`lecture-avatars`、`lecture-files`、`lecture-videos`、`lecture-attachments`）
5. 等待 Nacos 就绪

```bash
bash deploy/scripts/init-data.sh
```

脚本执行过程中会在终端输出彩色进度信息，完成后会显示初始化摘要。

### 2.6 验证部署

全部服务启动并初始化完成后，可通过以下地址访问各服务：

| 服务 | 访问地址 | 默认账号 |
|------|---------|---------|
| 管理后台 | http://localhost | admin / admin123 |
| API 网关 | http://localhost:8080 | — |
| Nacos 控制台 | http://localhost:8848/nacos | nacos / nacos |
| RabbitMQ 管理 | http://localhost:15672 | lecture / lecture_rabbitmq_2024 |
| MinIO 控制台 | http://localhost:9001 | lecture_minio / lecture_minio_2024 |
| Elasticsearch | http://localhost:9200 | — |

> **验证步骤：**
> 1. 打开管理后台 http://localhost，使用 `admin / admin123` 登录
> 2. 打开 Nacos 控制台 http://localhost:8848/nacos，确认所有微服务已注册
> 3. 打开 RabbitMQ 管理界面 http://localhost:15672，确认队列正常

---

## 3. 本地开发部署

本章介绍在本地开发环境中分别启动基础设施、后端微服务和前端应用的流程。

### 3.1 后端启动

#### 3.1.1 启动基础设施

仅启动中间件服务（不启动后端微服务和前端），用于本地开发调试：

```bash
# 仅启动 MySQL、Redis、Nacos、RabbitMQ、Elasticsearch、MinIO
docker compose up -d mysql redis nacos rabbitmq elasticsearch minio
```

等待所有中间件服务启动完成（可通过 `docker compose ps` 查看状态）。

#### 3.1.2 初始化数据库

等待 MySQL 容器健康检查通过后，手动导入初始化 SQL：

```bash
# 导入业务数据库初始化 SQL
docker exec -i lecture-mysql mysql -uroot -plecture_root_2024 lecture_system < backend/sql/init.sql

# 创建 Nacos 配置数据库
docker exec lecture-mysql mysql -uroot -plecture_root_2024 -e \
  "CREATE DATABASE IF NOT EXISTS nacos_config CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;"
```

#### 3.1.3 编译后端

```bash
cd backend

# 清理并编译所有模块（跳过测试以加快速度）
mvn clean install -DskipTests
```

编译成功后，各模块的 jar 包位于对应的 `target/` 目录下。

#### 3.1.4 启动各微服务

微服务之间有依赖关系，建议按以下顺序依次启动：

| 启动顺序 | 服务 | 模块 | 端口 | 启动命令 |
|---------|------|------|------|---------|
| 1 | API 网关 | lecture-gateway | 8080 | `java -jar lecture-gateway/target/lecture-gateway.jar` |
| 2 | 认证服务 | lecture-auth | 8081 | `java -jar lecture-auth/target/lecture-auth.jar` |
| 3 | 用户服务 | lecture-user | 8082 | `java -jar lecture-user/target/lecture-user.jar` |
| 4 | 讲座服务 | lecture-lecture | 8083 | `java -jar lecture-lecture/target/lecture-lecture.jar` |
| 5 | 专家服务 | lecture-expert | 8084 | `java -jar lecture-expert/target/lecture-expert.jar` |
| 6 | 报名签到服务 | lecture-enrollment | 8085 | `java -jar lecture-enrollment/target/lecture-enrollment.jar` |
| 7 | 评价互动服务 | lecture-review | 8086 | `java -jar lecture-review/target/lecture-review.jar` |
| 8 | 数据统计服务 | lecture-statistics | 8087 | `java -jar lecture-statistics/target/lecture-statistics.jar` |
| 9 | 通知消息服务 | lecture-notification | 8088 | `java -jar lecture-notification/target/lecture-notification.jar` |

**使用命令行启动示例：**

```bash
# 在 backend 目录下，分别打开终端窗口启动各服务
java -jar lecture-gateway/target/lecture-gateway.jar
java -jar lecture-auth/target/lecture-auth.jar
java -jar lecture-user/target/lecture-user.jar
java -jar lecture-lecture/target/lecture-lecture.jar
java -jar lecture-expert/target/lecture-expert.jar
java -jar lecture-enrollment/target/lecture-enrollment.jar
java -jar lecture-review/target/lecture-review.jar
java -jar lecture-statistics/target/lecture-statistics.jar
java -jar lecture-notification/target/lecture-notification.jar
```

**使用 IntelliJ IDEA 启动（推荐）：**

1. 使用 IDEA 导入 `backend` 目录作为 Maven 项目
2. 等待 Maven 依赖下载完成
3. 在 `src/main/java/com/lecture/<module>/` 目录下找到各模块的 `*Application.java` 启动类
4. 右键点击启动类，选择 `Run` 或 `Debug` 启动
5. 按上述顺序依次启动各服务

> **提示：** 本地开发时可在 IDEA 中配置 Spring Boot 启动配置，设置 `SPRING_PROFILES_ACTIVE=dev` 以使用开发环境配置。

### 3.2 管理后台前端启动

管理后台基于 Vue 3 + TypeScript + Vite 构建。

```bash
cd admin-web

# 安装依赖
npm install

# 启动开发服务器
npm run dev

# 访问 http://localhost:5173
```

> **API 代理配置：** 开发模式下 Vite 会自动将 API 请求代理到后端网关（默认 http://localhost:8080），具体代理规则参见 `admin-web/vite.config.ts`。

### 3.3 学生端小程序启动

学生端基于 uni-app (Vue 3) 构建，支持编译为微信小程序。

```bash
cd student-app

# 安装依赖
npm install

# 编译为微信小程序（开发模式）
npm run dev:mp-weixin

# 使用微信开发者工具导入 dist/dev/mp-weixin 目录
```

**微信开发者工具配置：**

1. 下载并安装 [微信开发者工具](https://developers.weixin.qq.com/miniprogram/dev/devtools/download.html)
2. 打开微信开发者工具，选择"导入项目"
3. 目录选择 `student-app/dist/dev/mp-weixin`
4. 填入微信小程序的 AppID（测试可使用测试号）
5. 点击"确定"即可预览

### 3.4 讲师端小程序启动

讲师端同样基于 uni-app (Vue 3) 构建。

```bash
cd teacher-app

# 安装依赖
npm install

# 编译为微信小程序（开发模式）
npm run dev:mp-weixin

# 使用微信开发者工具导入 dist/dev/mp-weixin 目录
```

操作步骤与学生端相同，导入 `teacher-app/dist/dev/mp-weixin` 目录即可。

---

## 4. 生产环境部署

### 4.1 使用生产配置

项目提供了专门的生产环境 Docker Compose 配置文件 `deploy/docker/docker-compose.prod.yml`，相比开发配置增加了以下特性：

- **资源限制：** 每个容器配置了 CPU 和内存的上限与预留值
- **自动重启：** 所有服务配置 `restart: always` 策略
- **日志管理：** 配置日志驱动为 `json-file`，限制单文件大小和文件数量，防止磁盘写满
- **环境变量引用：** 通过 `${VAR:-default}` 语法从 `.env` 文件读取配置

```bash
# 使用生产配置启动所有服务
docker compose -f deploy/docker/docker-compose.prod.yml up -d

# 查看服务状态
docker compose -f deploy/docker/docker-compose.prod.yml ps

# 查看日志
docker compose -f deploy/docker/docker-compose.prod.yml logs -f
```

> **生产环境资源配置参考（来自 docker-compose.prod.yml）：**
>
> | 服务 | CPU 限制 | 内存限制 | CPU 预留 | 内存预留 |
> |------|---------|---------|---------|---------|
> | MySQL | 2.0 | 1 GB | 0.5 | 256 MB |
> | Redis | 1.0 | 512 MB | 0.25 | 128 MB |
> | Nacos | 2.0 | 1.5 GB | 0.5 | 512 MB |
> | RabbitMQ | 1.0 | 512 MB | 0.25 | 128 MB |
> | Elasticsearch | 2.0 | 2 GB | 0.5 | 512 MB |
> | MinIO | 1.0 | 512 MB | 0.25 | 128 MB |
> | Gateway | 2.0 | 1.5 GB | 0.5 | 512 MB |
> | 其他微服务 | 1.0 | 768 MB | 0.25 | 256 MB |
> | 前端 / Nginx | 0.5 | 128 MB | 0.1 | 64 MB |

### 4.2 SSL 证书配置

生产环境必须启用 HTTPS。操作步骤如下：

#### 4.2.1 获取 SSL 证书

**方式一：使用 Let's Encrypt 免费证书（推荐）**

```bash
# 安装 certbot
sudo apt-get install -y certbot

# 申请证书（需先将域名 A 记录指向服务器 IP）
sudo certbot certonly --standalone -d your-domain.com

# 证书文件位置
# /etc/letsencrypt/live/your-domain.com/fullchain.pem  -> 证书
# /etc/letsencrypt/live/your-domain.com/privkey.pem     -> 私钥
```

**方式二：使用已有证书**

将证书文件放置到项目目录：

```bash
mkdir -p deploy/nginx/ssl

# 复制证书文件
cp /path/to/your/server.crt deploy/nginx/ssl/server.crt
cp /path/to/your/server.key deploy/nginx/ssl/server.key

# 设置文件权限
chmod 644 deploy/nginx/ssl/server.crt
chmod 600 deploy/nginx/ssl/server.key
```

#### 4.2.2 配置自动续期（Let's Encrypt）

```bash
# 测试续期命令
sudo certbot renew --dry-run

# 添加定时任务（每天凌晨 2 点检查续期）
echo "0 2 * * * root certbot renew --quiet --post-hook 'docker cp /etc/letsencrypt/live/your-domain.com/fullchain.pem lecture-system/deploy/nginx/ssl/server.crt && docker cp /etc/letsencrypt/live/your-domain.com/privkey.pem lecture-system/deploy/nginx/ssl/server.key && docker compose -f /path/to/lecture-system/deploy/docker/docker-compose.prod.yml restart nginx'" | sudo tee /etc/cron.d/certbot-renew
```

#### 4.2.3 更新 .env 中的证书路径

```bash
# .env 文件中确认以下配置
NGINX_SSL_CERT_PATH=./deploy/nginx/ssl/server.crt
NGINX_SSL_KEY_PATH=./deploy/nginx/ssl/server.key
```

### 4.3 域名配置

#### 4.3.1 修改 .env 域名

```bash
# .env 文件中修改
DOMAIN=lecture.example.com
```

#### 4.3.2 修改 Nginx 反向代理配置

编辑 `deploy/nginx/conf.d/lecture-api.conf`，将 `server_name` 替换为实际域名：

```nginx
# 修改前
server_name your-domain.com;

# 修改后
server_name lecture.example.com;
```

同时修改 HTTP 重定向部分：

```nginx
server {
    listen 80;
    server_name lecture.example.com;
    return 301 https://$host$request_uri;
}
```

#### 4.3.3 DNS 解析配置

在域名服务商处添加以下 DNS 记录：

| 记录类型 | 主机记录 | 记录值 | 说明 |
|---------|---------|--------|------|
| A | @ | 服务器公网 IP | 主域名 |
| A | api | 服务器公网 IP | API 子域名（可选） |
| A | minio | 服务器公网 IP | MinIO 子域名（可选） |

#### 4.3.4 重启 Nginx 使配置生效

```bash
docker compose -f deploy/docker/docker-compose.prod.yml restart nginx
```

### 4.4 微信小程序配置

#### 4.4.1 配置 AppID

在微信小程序的 `manifest.json` 文件中配置 AppID：

**学生端（`student-app/src/manifest.json`）：**

```json
{
  "mp-weixin": {
    "appid": "wx你的学生端AppID",
    "setting": {
      "urlCheck": false
    }
  }
}
```

**讲师端（`teacher-app/src/manifest.json`）：**

```json
{
  "mp-weixin": {
    "appid": "wx你的讲师端AppID",
    "setting": {
      "urlCheck": false
    }
  }
}
```

#### 4.4.2 配置服务器域名白名单

登录 [微信公众平台](https://mp.weixin.qq.com/)，在"开发 -> 开发管理 -> 服务器域名"中配置：

| 域名类型 | 配置值 | 说明 |
|---------|--------|------|
| request 合法域名 | `https://your-domain.com` | API 请求 |
| socket 合法域名 | `wss://your-domain.com` | WebSocket 连接 |
| uploadFile 合法域名 | `https://your-domain.com` | 文件上传 |
| downloadFile 合法域名 | `https://your-domain.com` | 文件下载 |

> **注意：** 域名必须为 HTTPS，且需通过 ICP 备案。开发阶段可在微信开发者工具中关闭"域名校验"。

#### 4.4.3 配置业务域名

在微信公众平台的"设置 -> 公众号设置 -> 功能设置"中，将 `your-domain.com` 添加为业务域名，并下载验证文件放置到 Nginx 的静态资源目录中。

---

## 5. 运维管理

### 5.1 服务管理

#### 启动与停止

```bash
# 启动所有服务（后台运行）
docker compose up -d

# 停止所有服务（保留数据）
docker compose down

# 停止所有服务并清除数据卷（谨慎使用！会删除数据库数据）
docker compose down -v

# 停止所有服务并清除数据卷及镜像
docker compose down -v --rmi all
```

#### 重启服务

```bash
# 重启所有服务
docker compose restart

# 重启单个服务
docker compose restart gateway
docker compose restart mysql
docker compose restart auth

# 重新构建并启动单个服务（代码更新后使用）
docker compose up -d --build gateway
```

#### 查看日志

```bash
# 查看所有服务日志（实时跟踪）
docker compose logs -f

# 查看指定服务日志（实时跟踪）
docker compose logs -f gateway
docker compose logs -f auth

# 查看最近 100 行日志
docker compose logs -f gateway --tail=100

# 查看指定时间段的日志
docker compose logs --since "2024-01-01T00:00:00" --until "2024-01-02T00:00:00" gateway
```

#### 查看服务状态

```bash
# 查看所有容器状态
docker compose ps

# 查看容器资源使用情况
docker stats

# 查看指定容器详情
docker inspect lecture-gateway
```

### 5.2 数据备份

项目提供了自动备份脚本 `deploy/scripts/backup.sh`，支持 MySQL 数据库和 MinIO 文件的备份。

#### 执行备份

```bash
# 执行备份脚本
bash deploy/scripts/backup.sh
```

**备份脚本执行流程：**

1. 检查 MySQL 和 MinIO 容器是否运行
2. 使用 `mysqldump` 导出所有业务数据库（`lecture_system`、`nacos_config` 等）
3. 使用 `mc mirror` 或 `docker cp` 备份 MinIO 存储桶数据
4. 将备份文件压缩为 `lecture_backup_<时间戳>.tar.gz`
5. 自动清理超过保留天数的旧备份

**备份文件存储位置：**

```
./backups/
  lecture_backup_20240101_120000.tar.gz
  lecture_backup_20240102_120000.tar.gz
  ...
```

#### 设置定时备份

```bash
# 添加 crontab 定时任务（每天凌晨 3 点执行备份）
(crontab -l 2>/dev/null; echo "0 3 * * * cd /path/to/lecture-system && bash deploy/scripts/backup.sh >> /var/log/lecture-backup.log 2>&1") | crontab -

# 查看已配置的定时任务
crontab -l
```

### 5.3 数据恢复

#### MySQL 数据恢复

```bash
# 查看备份文件
ls -la backups/

# 解压备份文件
tar -xzf backups/lecture_backup_20240101_120000.tar.gz -C /tmp/

# 恢复指定数据库
docker exec -i lecture-mysql mysql -uroot -plecture_root_2024 < /tmp/20240101_120000/mysql/lecture_system.sql

# 恢复 Nacos 配置库
docker exec -i lecture-mysql mysql -uroot -plecture_root_2024 < /tmp/20240101_120000/mysql/nacos_config.sql
```

> **注意：** 恢复前建议先备份当前数据。恢复操作会覆盖目标数据库中的现有数据。

#### MinIO 文件恢复

```bash
# 解压备份文件（如果尚未解压）
tar -xzf backups/lecture_backup_20240101_120000.tar.gz -C /tmp/

# 方式一：使用 mc 客户端恢复
mc alias set lecture-restore http://localhost:9000 lecture_minio lecture_minio_2024
mc mirror --overwrite /tmp/20240101_120000/minio/data/ lecture-restore

# 方式二：直接复制到容器
docker cp /tmp/20240101_120000/minio/data/. lecture-minio:/data/
```

### 5.4 服务监控

#### Docker 自带监控

```bash
# 实时查看所有容器的 CPU、内存、网络、磁盘 IO
docker stats

# 查看指定容器资源使用
docker stats lecture-gateway lecture-auth lecture-mysql
```

#### Nacos 服务列表

访问 Nacos 控制台查看微服务注册状态：

- 地址：http://localhost:8848/nacos
- 账号：`nacos` / `nacos`
- 导航至"服务管理 -> 服务列表"，确认所有微服务实例已注册且健康

#### RabbitMQ 管理界面

访问 RabbitMQ 管理界面查看消息队列状态：

- 地址：http://localhost:15672
- 账号：`lecture` / `lecture_rabbitmq_2024`
- 可查看队列数量、消息堆积情况、消费者状态等

#### Elasticsearch 健康检查

```bash
# 检查集群健康状态
curl http://localhost:9200/_cluster/health?pretty

# 查看索引列表
curl http://localhost:9200/_cat/indices?v
```

### 5.5 常见问题排查

#### 问题 1：服务启动失败

**现象：** `docker compose ps` 显示服务状态为 `Exited` 或 `Restarting`。

**排查步骤：**

```bash
# 查看服务日志，定位错误原因
docker compose logs gateway --tail=50

# 常见原因：
# - 端口被占用：修改 .env 中的端口配置
# - 内存不足：调整 JAVA_OPTS 或增加服务器内存
# - 依赖服务未就绪：检查 depends_on 配置和健康检查
```

#### 问题 2：数据库连接失败

**现象：** 后端服务日志中出现 `Communications link failure` 或 `Connection refused`。

**排查步骤：**

```bash
# 1. 检查 MySQL 容器是否运行
docker compose ps mysql

# 2. 检查 MySQL 健康状态
docker inspect --format='{{.State.Health.Status}}' lecture-mysql

# 3. 手动测试连接
docker exec -it lecture-mysql mysql -uroot -plecture_root_2024 -e "SELECT 1;"

# 4. 检查网络连通性
docker exec lecture-gateway ping -c 3 mysql
```

#### 问题 3：Nacos 注册失败

**现象：** 后端服务启动后未出现在 Nacos 服务列表中。

**排查步骤：**

```bash
# 1. 检查 Nacos 是否启动
docker compose ps nacos
curl http://localhost:8848/nacos/v1/ns/service/list

# 2. 检查 Nacos 配置数据库是否存在
docker exec lecture-mysql mysql -uroot -plecture_root_2024 -e "SHOW DATABASES LIKE 'nacos_config';"

# 3. 查看 Nacos 日志
docker compose logs nacos --tail=100

# 4. 确认后端服务配置中的 Nacos 地址是否正确
```

#### 问题 4：前端 API 请求 404

**现象：** 管理后台页面加载正常，但 API 请求返回 404。

**排查步骤：**

```bash
# 1. 检查网关是否正常运行
docker compose ps gateway
curl http://localhost:8080/actuator/health

# 2. 检查网关路由配置
docker compose logs gateway | grep -i "route"

# 3. 检查 Nginx 反向代理配置
docker compose logs nginx --tail=50

# 4. 确认前端请求路径与网关路由前缀匹配
```

#### 问题 5：小程序无法连接服务器

**现象：** 微信小程序中请求接口失败或超时。

**排查步骤：**

```bash
# 1. 确认服务器域名已配置 HTTPS
curl -I https://your-domain.com

# 2. 确认域名已在微信公众平台配置为服务器域名白名单

# 3. 确认域名已通过 ICP 备案

# 4. 检查服务器防火墙是否放行 443 端口
sudo ufw status
sudo ufw allow 443/tcp

# 5. 检查 Nginx 日志
docker compose logs nginx --tail=100
```

#### 问题 6：内存不足

**现象：** 服务频繁重启，`docker stats` 显示内存使用率接近 100%。

**解决方案：**

```bash
# 方案一：调整 JVM 内存参数（在 .env 中修改）
JAVA_OPTS=-Xms256m -Xmx384m

# 方案二：调整 Elasticsearch 内存（在 .env 中修改）
ES_JAVA_OPTS=-Xms512m -Xmx512m

# 方案三：调整 Redis 最大内存（修改 docker-compose.yml 中 redis 的 command 参数）
# --maxmemory 128mb

# 方案四：增加服务器物理内存或使用更大的云服务器实例

# 方案五：减少同时运行的微服务数量（仅启动必需的服务）
```

---

## 6. 架构说明

### 6.1 系统架构图

系统采用微服务架构，通过 API 网关统一对外暴露接口，各微服务独立部署、独立数据库、通过 Nacos 进行服务注册与发现。

```
                          +-------------------+
                          |    客户端          |
                          |  (Web / 小程序)    |
                          +--------+----------+
                                   |
                                   v
                          +--------+----------+
                          |      Nginx        |
                          |  (反向代理/SSL)    |
                          |  端口: 80/443     |
                          +--------+----------+
                                   |
                                   v
                          +--------+----------+
                          |     Gateway       |
                          |   API 网关        |
                          |   端口: 8080      |
                          +---+----+----+-----+
                              |    |    |
              +---------------+    |    +---------------+
              |                    |                    |
              v                    v                    v
     +--------+--------+ +--------+--------+ +--------+--------+
     |      Auth        | |      User       | |     Lecture     |
     |   认证服务        | |   用户服务       | |    讲座服务      |
     |   端口: 8081     | |   端口: 8082     | |   端口: 8083    |
     +-----------------+ +-----------------+ +-----------------+
              |
              v
     +--------+--------+ +--------+--------+ +--------+--------+
     |     Expert       | |   Enrollment    | |     Review      |
     |   专家服务        | |  报名签到服务    | |   评价互动服务   |
     |   端口: 8084     | |   端口: 8085     | |   端口: 8086    |
     +-----------------+ +-----------------+ +-----------------+

     +--------+--------+ +--------+--------+
     |  Statistics      | |  Notification   |
     |  数据统计服务     | |  通知消息服务    |
     |  端口: 8087      | |  端口: 8088     |
     +-----------------+ +-----------------+
              |                    |
              v                    v
     +--------+------------------------------------------+
     |              基础设施层                             |
     |                                                   |
     |  +-------+  +-------+  +------+  +----------+     |
     |  | MySQL |  | Redis |  |  ES  | | RabbitMQ |     |
     |  | 3306  |  | 6379  |  | 9200 | | 5672     |     |
     |  +-------+  +-------+  +------+ +----------+     |
     |                                                   |
     |  +----------+                                     |
     |  |  MinIO   |                                     |
     |  | 9000/9001|                                     |
     |  +----------+                                     |
     +---------------------------------------------------+
```

### 6.2 端口清单

| 服务 | 端口 | 说明 |
|------|------|------|
| Nginx | 80 / 443 | 反向代理（HTTP / HTTPS） |
| Gateway | 8080 | API 网关 |
| Auth | 8081 | 认证服务 |
| User | 8082 | 用户服务 |
| Lecture | 8083 | 讲座服务 |
| Expert | 8084 | 专家服务 |
| Enrollment | 8085 | 报名签到服务 |
| Review | 8086 | 评价互动服务 |
| Statistics | 8087 | 数据统计服务 |
| Notification | 8088 | 通知消息服务 |
| MySQL | 3306 | 数据库 |
| Redis | 6379 | 缓存 |
| Nacos | 8848 / 9848 | 注册中心 / 配置中心（9848 为 gRPC 端口） |
| RabbitMQ | 5672 / 15672 | 消息队列（AMQP / 管理界面） |
| Elasticsearch | 9200 | 搜索引擎 |
| MinIO | 9000 / 9001 | 对象存储（S3 API / 控制台） |

### 6.3 服务依赖关系

| 服务 | 依赖的基础设施 | 说明 |
|------|--------------|------|
| Gateway | Nacos, Redis | 网关路由转发、限流 |
| Auth | Nacos, MySQL, Redis | 用户认证、Token 管理 |
| User | Nacos, MySQL, Redis | 用户管理、权限控制 |
| Lecture | Nacos, MySQL, Redis | 讲座 CRUD、标签管理 |
| Expert | Nacos, MySQL | 专家信息管理 |
| Enrollment | Nacos, MySQL, Redis | 报名、签到、黑名单 |
| Review | Nacos, MySQL | 评价、评论 |
| Statistics | Nacos, MySQL, Elasticsearch | 数据统计、行为分析 |
| Notification | Nacos, MySQL, RabbitMQ | 消息通知、模板管理 |

### 6.4 目录结构说明

```
lecture-system/
├── admin-web/                  # 管理后台前端（Vue 3 + Vite）
│   ├── src/                    # 源代码
│   ├── Dockerfile              # 前端构建镜像
│   └── nginx.conf              # 前端 Nginx 配置
├── backend/                    # 后端微服务（Spring Cloud）
│   ├── sql/init.sql            # 数据库初始化 SQL
│   ├── Dockerfile              # 后端多阶段构建镜像
│   ├── pom.xml                 # Maven 父 POM
│   ├── lecture-common/         # 公共模块
│   ├── lecture-gateway/        # API 网关
│   ├── lecture-auth/           # 认证服务
│   ├── lecture-user/           # 用户服务
│   ├── lecture-lecture/        # 讲座服务
│   ├── lecture-expert/         # 专家服务
│   ├── lecture-enrollment/     # 报名签到服务
│   ├── lecture-review/         # 评价互动服务
│   ├── lecture-statistics/     # 数据统计服务
│   └── lecture-notification/   # 通知消息服务
├── student-app/                # 学生端小程序（uni-app）
│   └── src/                    # 源代码
├── teacher-app/                # 讲师端小程序（uni-app）
│   └── src/                    # 源代码
├── deploy/                     # 部署相关文件
│   ├── docker/
│   │   └── docker-compose.prod.yml   # 生产环境 Compose 配置
│   ├── nginx/
│   │   ├── nginx.conf               # Nginx 主配置
│   │   ├── conf.d/lecture-api.conf  # API 反向代理配置
│   │   └── ssl/                     # SSL 证书目录
│   └── scripts/
│       ├── deploy.sh                # 一键部署脚本
│       ├── init-data.sh             # 数据初始化脚本
│       └── backup.sh                # 数据备份脚本
├── docker-compose.yml           # 开发环境 Compose 配置
├── .env.example                # 环境变量模板
└── .gitignore                  # Git 忽略规则
```

---

## 7. 安全建议

### 7.1 修改默认密码

**所有默认密码仅用于开发和测试环境，生产环境部署前必须修改。** 需要修改的密码包括：

| 服务 | 配置变量 | 默认值 | 修改位置 |
|------|---------|--------|---------|
| MySQL | `MYSQL_ROOT_PASSWORD` | `lecture_root_2024` | `.env` |
| Redis | `REDIS_PASSWORD` | `lecture_redis_2024` | `.env` |
| RabbitMQ | `RABBITMQ_PASSWORD` | `lecture_rabbitmq_2024` | `.env` |
| MinIO | `MINIO_ROOT_PASSWORD` | `lecture_minio_2024` | `.env` |
| Nacos | 内置默认 | `nacos/nacos` | Nacos 控制台修改 |
| 管理后台 | — | `admin/admin123` | 登录后修改 |

```bash
# 生成随机密码的方法
openssl rand -base64 16
```

### 7.2 配置防火墙规则

生产环境应仅开放必要的端口，其余端口仅允许内网访问：

```bash
# Ubuntu UFW 防火墙配置
sudo ufw default deny incoming
sudo ufw default allow outgoing

# 仅开放对外端口
sudo ufw allow 80/tcp      # HTTP（重定向到 HTTPS）
sudo ufw allow 443/tcp     # HTTPS
sudo ufw allow 22/tcp      # SSH（建议改为非标准端口）

# 启用防火墙
sudo ufw enable

# 查看防火墙状态
sudo ufw status
```

> **注意：** MySQL (3306)、Redis (6379)、RabbitMQ (5672)、Elasticsearch (9200)、MinIO (9000) 等中间件端口**不应**对外暴露。Docker Compose 默认将端口映射到 `0.0.0.0`，生产环境建议修改为仅绑定 `127.0.0.1`：

```yaml
# docker-compose.prod.yml 中修改端口绑定
ports:
  - "127.0.0.1:3306:3306"  # 仅本机可访问
```

### 7.3 启用 HTTPS

- 使用 Let's Encrypt 或其他 CA 机构签发的 SSL 证书
- 配置 Nginx 强制 HTTPS 重定向（项目已默认配置）
- 启用 HSTS（HTTP 严格传输安全）头（项目 Nginx 配置已包含）
- 仅允许 TLSv1.2 和 TLSv1.3 协议

### 7.4 定期更新依赖

```bash
# 更新 Docker 基础镜像
docker compose pull
docker compose up -d

# 更新系统安全补丁（Ubuntu）
sudo apt-get update && sudo apt-get upgrade -y

# 前端依赖安全审计
cd admin-web && npm audit
cd student-app && npm audit
cd teacher-app && npm audit

# 后端依赖安全检查（使用 OWASP Dependency-Check）
mvn org.owasp:dependency-check-maven:check
```

### 7.5 配置数据库访问白名单

```bash
# MySQL 配置仅允许 Docker 网络和本机访问
# 在 MySQL 配置文件中添加
bind-address = 127.0.0.1

# 或通过 Docker 网络隔离（推荐）
# 不将 MySQL 端口映射到宿主机，仅通过 Docker 内部网络访问
```

### 7.6 开启操作日志审计

系统已内置操作日志功能（`SysOperationLog` 实体 + `@OperationLog` 注解），生产环境建议：

1. 确保所有管理操作接口已添加 `@OperationLog` 注解
2. 定期检查操作日志，发现异常行为
3. 配置日志保留策略，避免日志表过大

```sql
-- 查看最近操作日志
SELECT * FROM sys_operation_log ORDER BY create_time DESC LIMIT 100;

-- 清理 90 天前的操作日志
DELETE FROM sys_operation_log WHERE create_time < DATE_SUB(NOW(), INTERVAL 90 DAY);
```

### 7.7 其他安全建议

- **禁用 Nacos 默认账号：** 登录 Nacos 控制台后，修改默认密码或创建新用户并禁用默认账号
- **Elasticsearch 安全：** 生产环境建议启用 X-Pack Security（`xpack.security.enabled=true`）
- **定期备份：** 配置自动备份定时任务（参见 5.2 节），并将备份文件同步到远程存储
- **容器安全：** 不使用 `root` 用户运行容器，生产环境镜像已使用 `eclipse-temurin:17-jre-alpine` 基础镜像
- **网络隔离：** 使用 Docker 自定义网络隔离前端、后端和基础设施
- **入侵检测：** 配置日志监控告警，对异常登录、频繁请求等行为进行告警
