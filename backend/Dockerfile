# ================================================
# 后端 Dockerfile - 多阶段构建优化
# ================================================

# 阶段1: 构建
FROM maven:3.9-eclipse-temurin-17 AS builder

WORKDIR /app

# 复制 pom.xml 和配置文件
COPY pom.xml .
COPY src ./src

# 配置阿里云 Maven 镜像加速
RUN mkdir -p /usr/share/maven/ref/conf \
 && echo '<?xml version="1.0" encoding="UTF-8"?><settings xmlns="http://maven.apache.org/SETTINGS/1.2.0" xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance" xsi:schemaLocation="http://maven.apache.org/SETTINGS/1.2.0 https://maven.apache.org/xsd/settings-1.2.0.xsd"><mirrors><mirror><id>aliyun</id><mirrorOf>*</mirrorOf><name>Aliyun Maven</name><url>https://maven.aliyun.com/repository/public</url></mirror></mirrors></settings>' > /usr/share/maven/ref/conf/settings.xml

# 构建项目（跳过测试）
RUN mvn clean package -DskipTests -q

# 阶段2: 运行
FROM eclipse-temurin:17-jre-alpine

# 安全加固：创建非 root 用户
RUN addgroup -g 1001 -S appgroup && \
    adduser -u 1001 -S appuser -G appgroup

WORKDIR /app

# 添加构建产物
COPY --from=builder --chown=appuser:appgroup /app/target/*.jar app.jar

# 创建上传目录
RUN mkdir -p /app/uploads && chown -R appuser:appgroup /app/uploads

# 暴露端口
EXPOSE 8080

# JVM 优化参数（可自定义）
ENV JAVA_OPTS="-Xms${JAVA_HEAP_MIN:-256m} -Xmx${JAVA_HEAP_MAX:-512m} -XX:+UseG1GC -XX:+HeapDumpOnOutOfMemoryError -XX:HeapDumpPath=/app/logs"

# 创建日志目录
RUN mkdir -p /app/logs && chown -R appuser:appgroup /app/logs

# 切换到非 root 用户
USER appuser

# 启动命令
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
