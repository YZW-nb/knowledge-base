package com.enterprise.knowledge;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.redis.repository.configuration.EnableRedisRepositories;

/**
 * 企业知识库问答系统 - 主启动类
 * 
 * @author Enterprise Team
 */
@SpringBootApplication
@MapperScan("com.enterprise.knowledge.mapper")
@EnableRedisRepositories
public class KnowledgeBaseApplication {

    public static void main(String[] args) {
        SpringApplication.run(KnowledgeBaseApplication.class, args);
        System.out.println("""
            
            ╔═══════════════════════════════════════════════════════════════╗
            ║                                                               ║
            ║     🏢 企业知识库问答系统启动成功！                              ║
            ║                                                               ║
            ║     📚 Swagger UI: http://localhost:8080/swagger-ui.html      ║
            ║     📄 API Docs:  http://localhost:8080/api-docs             ║
            ║     💚 健康检查:  http://localhost:8080/actuator/health       ║
            ║                                                               ║
            ╚═══════════════════════════════════════════════════════════════╝
            """);
    }
}
