package com.enterprise.knowledge.config;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * 安全配置类
 */
@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            // 禁用 CSRF（前后端分离项目）
            .csrf(AbstractHttpConfigurer::disable)
            // 配置 CORS
            .cors(cors -> cors.configurationSource(request -> {
                var corsConfig = new org.springframework.web.cors.CorsConfiguration();
                corsConfig.addAllowedOriginPattern("*");
                corsConfig.addAllowedMethod(org.springframework.http.HttpMethod.GET);
                corsConfig.addAllowedMethod(org.springframework.http.HttpMethod.POST);
                corsConfig.addAllowedMethod(org.springframework.http.HttpMethod.PUT);
                corsConfig.addAllowedMethod(org.springframework.http.HttpMethod.DELETE);
                corsConfig.addAllowedMethod(org.springframework.http.HttpMethod.OPTIONS);
                corsConfig.addAllowedHeader("*");
                corsConfig.setAllowCredentials(true);
                corsConfig.setMaxAge(3600L);
                return corsConfig;
            }))
            // 禁用 Session
            .sessionManagement(session -> 
                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            // 配置请求授权
            .authorizeHttpRequests(auth -> auth
                // 允许访问的路径
                .requestMatchers(
                    "/api/auth/**",           // 认证接口
                    "/swagger-ui/**",         // Swagger UI
                    "/swagger-ui.html",       // Swagger UI
                    "/api-docs/**",           // API 文档
                    "/v3/api-docs/**",        // OpenAPI 文档
                    "/doc.html",              // Knife4j 文档
                    "/webjars/**",            // WebJars
                    "/error",                // 错误页面
                    "/api/chat/**",           // 聊天接口（可选认证）
                    "/actuator/**"           // 健康检查端点
                ).permitAll()
                // 其他请求需要认证
                .anyRequest().authenticated()
            )
            // 添加 JWT 过滤器
            .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    /**
     * 密码编码器
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
