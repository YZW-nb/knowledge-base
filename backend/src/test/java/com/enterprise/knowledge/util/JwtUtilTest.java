package com.enterprise.knowledge.util;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

/**
 * JWT 工具类单元测试
 */
@SpringBootTest
class JwtUtilTest {

    @Autowired
    private JwtUtil jwtUtil;

    @Test
    void testGenerateToken() {
        String token = jwtUtil.generateToken(1L, "testuser");
        
        assertNotNull(token);
        assertFalse(token.isEmpty());
    }

    @Test
    void testGetUserIdFromToken() {
        String token = jwtUtil.generateToken(123L, "testuser");
        Long userId = jwtUtil.getUserIdFromToken(token);
        
        assertEquals(123L, userId);
    }

    @Test
    void testGetUsernameFromToken() {
        String token = jwtUtil.generateToken(1L, "testuser");
        String username = jwtUtil.getUsernameFromToken(token);
        
        assertEquals("testuser", username);
    }

    @Test
    void testValidateToken() {
        String token = jwtUtil.generateToken(1L, "testuser");
        
        assertTrue(jwtUtil.validateToken(token));
        assertFalse(jwtUtil.validateToken("invalid.token.here"));
    }

    @Test
    void testTokenExpiration() {
        // 生成一个短期token（需要配置中设置较短过期时间用于测试）
        String token = jwtUtil.generateToken(1L, "testuser");
        
        // 验证token未过期
        assertFalse(jwtUtil.isTokenExpired(token));
    }

    @Test
    void testInvalidToken() {
        assertThrows(Exception.class, () -> {
            jwtUtil.getUserIdFromToken("invalid.token");
        });
    }
}
