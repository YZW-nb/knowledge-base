package com.enterprise.knowledge.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.enterprise.knowledge.dto.LoginRequest;
import com.enterprise.knowledge.dto.RegisterRequest;
import com.enterprise.knowledge.entity.User;
import com.enterprise.knowledge.exception.BusinessException;
import com.enterprise.knowledge.mapper.UserMapper;
import com.enterprise.knowledge.service.UserService;
import com.enterprise.knowledge.util.JwtUtil;
import com.enterprise.knowledge.vo.UserVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

/**
 * 用户服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    private final JwtUtil jwtUtil;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Override
    public UserVO register(RegisterRequest request) {
        // 检查用户名是否已存在
        User existingUser = findByUsername(request.getUsername());
        if (existingUser != null) {
            throw new BusinessException("用户名已存在");
        }

        // 创建新用户
        User user = User.builder()
                .username(request.getUsername())
                .password(passwordEncoder.encode(request.getPassword()))
                .nickname(request.getNickname() != null ? request.getNickname() : request.getUsername())
                .email(request.getEmail())
                .status(1)
                .build();

        boolean saved = this.save(user);
        if (!saved) {
            throw new BusinessException("注册失败");
        }

        log.info("用户注册成功: {}", user.getUsername());
        
        // 生成Token并返回
        String token = jwtUtil.generateToken(user.getId(), user.getUsername());
        return buildUserVO(user, token);
    }

    @Override
    public UserVO login(LoginRequest request) {
        User user = findByUsername(request.getUsername());
        if (user == null) {
            throw new BusinessException("用户名或密码错误");
        }

        if (user.getStatus() != 1) {
            throw new BusinessException("账号已被禁用");
        }

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new BusinessException("用户名或密码错误");
        }

        log.info("用户登录成功: {}", user.getUsername());
        
        // 生成Token
        String token = jwtUtil.generateToken(user.getId(), user.getUsername());
        return buildUserVO(user, token);
    }

    @Override
    public User findByUsername(String username) {
        return this.getOne(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, username)
                .eq(User::getDeleted, 0));
    }

    @Override
    public UserVO getCurrentUser(Long userId) {
        User user = this.getById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        return buildUserVO(user, null);
    }

    /**
     * 构建用户VO
     */
    private UserVO buildUserVO(User user, String token) {
        UserVO vo = UserVO.builder()
                .id(user.getId())
                .username(user.getUsername())
                .nickname(user.getNickname())
                .email(user.getEmail())
                .avatar(user.getAvatar())
                .build();
        
        if (token != null) {
            vo.setToken(token);
        }
        
        return vo;
    }
}
