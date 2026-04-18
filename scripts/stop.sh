#!/bin/bash
# ================================================
# 停止脚本 - 企业知识库问答系统
# ================================================

set -e

# 颜色输出
RED='\033[0;31m'
GREEN='\033[0;32m'
NC='\033[0m'

echo -e "${GREEN}========================================${NC}"
echo -e "${GREEN}  企业知识库问答系统 - 停止脚本${NC}"
echo -e "${GREEN}========================================${NC}"

# 确定 docker-compose 命令
DOCKER_COMPOSE="docker-compose"
if ! command -v docker-compose &> /dev/null; then
    DOCKER_COMPOSE="docker compose"
fi

# 停止服务
echo -e "${GREEN}正在停止服务...${NC}"
${DOCKER_COMPOSE} down

# 清理未使用的镜像和容器
echo -e "${GREEN}清理未使用的资源...${NC}"
docker system prune -f

echo -e "${GREEN}========================================${NC}"
echo -e "${GREEN}  服务已停止${NC}"
echo -e "${GREEN}========================================${NC}"
