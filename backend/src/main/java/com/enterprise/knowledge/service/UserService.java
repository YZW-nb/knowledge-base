package com.enterprise.knowledge.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.enterprise.knowledge.dto.LoginRequest;
import com.enterprise.knowledge.dto.RegisterRequest;
import com.enterprise.knowledge.entity.User;
import com.enterprise.knowledge.vo.UserVO;

/**
 * 用户服务接口
 */
public interface UserService extends IService<User> {

    /**
     * 用户注册
     */
    UserVO register(RegisterRequest request);

    /**
     * 用户登录
     */
    UserVO login(LoginRequest request);

    /**
     * 根据用户名查询用户
     */
    User findByUsername(String username);

    /**
     * 获取当前用户信息
     */
    UserVO getCurrentUser(Long userId);
}
