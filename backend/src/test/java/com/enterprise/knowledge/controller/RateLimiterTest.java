package com.enterprise.knowledge.controller;

import com.enterprise.knowledge.annotation.RateLimiter;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 限流注解单元测试
 */
class RateLimiterTest {

    @Test
    void testAnnotationAttributes() throws NoSuchMethodException {
        Method method = TestController.class.getMethod("limitedMethod");
        RateLimiter annotation = method.getAnnotation(RateLimiter.class);
        
        assertNotNull(annotation);
        assertEquals("test:", annotation.key());
        assertEquals(60, annotation.window());
        assertEquals(10, annotation.maxRequests());
        assertEquals("请求过于频繁", annotation.message());
    }

    @Test
    void testAnnotationDefaultValues() throws NoSuchMethodException {
        Method method = TestController.class.getMethod("defaultLimitedMethod");
        RateLimiter annotation = method.getAnnotation(RateLimiter.class);
        
        assertNotNull(annotation);
        assertEquals("rate_limit:", annotation.key());
        assertEquals(60, annotation.window());
        assertEquals(100, annotation.maxRequests());
    }

    // 测试用的控制器类
    static class TestController {
        @RateLimiter(key = "test:", window = 60, maxRequests = 10, message = "请求过于频繁")
        public void limitedMethod() {}

        @RateLimiter
        public void defaultLimitedMethod() {}
    }
}
