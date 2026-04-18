#!/bin/bash
# ================================================
# 启动脚本 - 企业知识库问答系统
# ================================================

set -e

# 颜色输出
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m'

echo -e "${GREEN}========================================${NC}"
echo -e "${GREEN}  企业知识库问答系统 - 启动脚本${NC}"
echo -e "${GREEN}========================================${NC}"

# 检查 .env 文件
if [ ! -f .env ]; then
    if [ -f .env.example ]; then
        echo -e "${YELLOW}警告: .env 文件不存在，正在从 .env.example 创建...${NC}"
        cp .env.example .env
        echo -e "${RED}错误: 请编辑 .env 文件填写真实的配置信息！${NC}"
        exit 1
    else
        echo -e "${RED}错误: .env 文件不存在！${NC}"
        exit 1
    fi
fi

# 检查 Docker
if ! command -v docker &> /dev/null; then
    echo -e "${RED}错误: Docker 未安装！${NC}"
    exit 1
fi

if ! command -v docker-compose &> /dev/null && ! docker compose version &> /dev/null; then
    echo -e "${RED}错误: Docker Compose 未安装！${NC}"
    exit 1
fi

# 确定 docker-compose 命令
DOCKER_COMPOSE="docker-compose"
if ! command -v docker-compose &> /dev/null; then
    DOCKER_COMPOSE="docker compose"
fi

# 启动服务
echo -e "${GREEN}正在启动服务...${NC}"

# 加载 .env 文件并执行
set -a
source .env
set +a

${DOCKER_COMPOSE} up -d

# 等待服务启动
echo -e "${GREEN}等待服务就绪...${NC}"
sleep 10

# 检查服务状态
echo -e "${GREEN}检查服务状态...${NC}"
${DOCKER_COMPOSE} ps

echo -e "${GREEN}========================================${NC}"
echo -e "${GREEN}  服务已启动！${NC}"
echo -e "${GREEN}  前端地址: http://localhost${NC}"
echo -e "${GREEN}  后端地址: http://localhost:8080${NC}"
echo -e "${GREEN}  API 文档: http://localhost/swagger-ui.html${NC}"
echo -e "${GREEN}========================================${NC}"
echo -e "${YELLOW}查看日志: ${DOCKER_COMPOSE} logs -f${NC}"
echo -e "${YELLOW}停止服务: ${DOCKER_COMPOSE} down${NC}"
