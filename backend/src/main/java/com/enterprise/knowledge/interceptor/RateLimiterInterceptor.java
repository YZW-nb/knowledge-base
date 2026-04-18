package com.enterprise.knowledge.interceptor;

import com.enterprise.knowledge.annotation.RateLimiter;
import com.enterprise.knowledge.exception.BusinessException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.Arrays;
import java.util.concurrent.TimeUnit;

/**
 * 接口限流拦截器
 * 基于 Redis 滑动窗口算法实现分布式限流
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class RateLimiterInterceptor implements HandlerInterceptor {

    private final StringRedisTemplate redisTemplate;

    /**
     * Redis Lua 脚本：滑动窗口限流
     * 返回 1 表示允许，0 表示拒绝
     */
    private static final String RATE_LIMIT_SCRIPT = """
        local key = KEYS[1]
        local window = tonumber(ARGV[1])
        local maxRequests = tonumber(ARGV[2])
        local currentTime = tonumber(ARGV[3])
        
        -- 删除窗口外的旧数据
        redis.call('ZREMRANGEBYSCORE', key, 0, currentTime - window * 1000)
        
        -- 统计当前窗口内的请求数
        local count = redis.call('ZCARD', key)
        
        if count < maxRequests then
            -- 添加当前请求
            redis.call('ZADD', key, currentTime, currentTime .. ':' .. math.random())
            redis.call('EXPIRE', key, window)
            return 1
        else
            return 0
        end
        """;

    private final DefaultRedisScript<Long> script = new DefaultRedisScript<>(RATE_LIMIT_SCRIPT, Long.class);

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if (!(handler instanceof HandlerMethod handlerMethod)) {
            return true;
        }

        RateLimiter rateLimiter = handlerMethod.getMethodAnnotation(RateLimiter.class);
        if (rateLimiter == null) {
            return true;
        }

        // 获取限流 key（使用 IP + 用户ID + 接口路径）
        String userId = getUserId(request);
        String ip = getClientIp(request);
        String path = request.getRequestURI();
        String key = rateLimiter.key() + ip + ":" + userId + ":" + path;

        long currentTime = System.currentTimeMillis();

        try {
            Long result = redisTemplate.execute(
                    script,
                    Arrays.asList(key),
                    String.valueOf(rateLimiter.window()),
                    String.valueOf(rateLimiter.maxRequests()),
                    String.valueOf(currentTime)
            );

            if (result == null || result == 0) {
                log.warn("请求被限流: key={}, ip={}, path={}", key, ip, path);
                throw new BusinessException(rateLimiter.message());
            }

            return true;
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            // Redis 异常时放行，避免影响正常业务
            log.error("限流检查异常", e);
            return true;
        }
    }

    /**
     * 获取用户ID（从请求头或Token中获取）
     */
    private String getUserId(HttpServletRequest request) {
        String userId = request.getHeader("X-User-Id");
        if (userId == null || userId.isEmpty()) {
            userId = "anonymous";
        }
        return userId;
    }

    /**
     * 获取客户端IP
     */
    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        // 多级代理时取第一个IP
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }
}
