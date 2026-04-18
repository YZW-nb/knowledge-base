# ================================================
# 前端 Dockerfile - 优化构建缓存
# ================================================

# 阶段1: 构建
FROM node:20-alpine AS builder

WORKDIR /app

# 先复制依赖文件，利用 Docker 构建缓存
COPY package*.json ./

# 使用淘宝 npm 镜像加速
RUN npm config set registry https://registry.npmmirror.com && \
    npm install --prefer-offline --no-audit

# 复制源代码
COPY . .

# 构建项目
RUN npm run build

# 阶段2: 运行（Nginx）
FROM nginx:alpine

# 复制构建产物
COPY --from=builder /app/dist /usr/share/nginx/html

# 复制 Nginx 配置
COPY nginx.conf /etc/nginx/nginx.conf
COPY default.conf /etc/nginx/conf.d/default.conf

# 创建健康检查页面
RUN echo '{"status":"ok"}' > /usr/share/nginx/html/health.json

# 暴露端口
EXPOSE 80 443

# 启动命令
CMD ["nginx", "-g", "daemon off;"]
