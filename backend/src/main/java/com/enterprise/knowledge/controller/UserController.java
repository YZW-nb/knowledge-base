package com.enterprise.knowledge.controller;

import com.enterprise.knowledge.entity.User;
import com.enterprise.knowledge.service.UserService;
import com.enterprise.knowledge.util.JwtUtil;
import com.enterprise.knowledge.vo.UserVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * 用户控制器
 */
@Tag(name = "用户管理", description = "用户信息接口")
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@CrossOrigin(originPatterns = "*")
@SecurityRequirement(name = "bearerAuth")
public class UserController {

    private final UserService userService;
    private final JwtUtil jwtUtil;

    /**
     * 获取当前用户信息
     */
    @Operation(summary = "获取当前用户信息", description = "获取登录用户的信息")
    @GetMapping("/me")
    public ResponseEntity<ApiResponse<UserVO>> getCurrentUser(@RequestHeader("Authorization") String authHeader) {
        Long userId = jwtUtil.getUserIdFromToken(authHeader.replace("Bearer ", ""));
        UserVO userVO = userService.getCurrentUser(userId);
        return ResponseEntity.ok(ApiResponse.success(userVO));
    }

    /**
     * 更新用户信息
     */
    @Operation(summary = "更新用户信息", description = "更新当前用户的昵称、邮箱等信息")
    @PutMapping("/me")
    public ResponseEntity<ApiResponse<UserVO>> updateUser(
            @RequestHeader("Authorization") String authHeader,
            @RequestBody UserVO userVO) {
        Long userId = jwtUtil.getUserIdFromToken(authHeader.replace("Bearer ", ""));
        
        User user = userService.getById(userId);
        if (userVO.getNickname() != null) {
            user.setNickname(userVO.getNickname());
        }
        if (userVO.getEmail() != null) {
            user.setEmail(userVO.getEmail());
        }
        if (userVO.getAvatar() != null) {
            user.setAvatar(userVO.getAvatar());
        }
        
        userService.updateById(user);
        
        UserVO result = userService.getCurrentUser(userId);
        return ResponseEntity.ok(ApiResponse.success("更新成功", result));
    }
}
