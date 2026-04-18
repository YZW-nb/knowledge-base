package com.enterprise.knowledge.annotation;

import java.lang.annotation.*;

/**
 * 接口限流注解
 * 配合 RateLimiterInterceptor 使用
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RateLimiter {
    
    /**
     * 限流 key 前缀
     */
    String key() default "rate_limit:";

    /**
     * 限流时间窗口（秒）
     */
    int window() default 60;

    /**
     * 时间窗口内允许的最大请求数
     */
    int maxRequests() default 100;

    /**
     * 限流提示消息
     */
    String message() default "请求过于频繁，请稍后再试";
}
