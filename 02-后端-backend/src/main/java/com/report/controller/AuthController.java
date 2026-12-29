package com.report.controller;

import com.report.annotation.OperLog;
import com.report.common.Result;
import com.report.entity.User;
import com.report.mapper.UserMapper;
import com.report.util.JwtUtil;
import org.springframework.util.DigestUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/**
 * 认证接口：登录（签发 JWT Token）
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Resource
    private UserMapper userMapper;

    /**
     * 登录接口
     * 路径：POST /api/auth/login
     * 参数：{ "username": "admin", "password": "123456" }
     * 返回：{ code, msg, data: { token, username, role } }
     */
    @OperLog(value = "用户登录")
    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody Map<String, String> body) {
        String username = body.get("username");
        String password = body.get("password");

        // 入参校验：账号密码不能为空
        if (username == null || username.trim().isEmpty()
                || password == null || password.trim().isEmpty()) {
            return Result.fail(400, "账号和密码不能为空");
        }

        // 查询用户，并比对 MD5 加密后的密码
        User user = userMapper.findByUsername(username.trim());
        String md5 = DigestUtils.md5DigestAsHex(password.getBytes(StandardCharsets.UTF_8));
        if (user == null || !md5.equals(user.getPassword())) {
            return Result.fail(401, "账号或密码错误");
        }

        // 登录成功：签发 Token，返回用户信息
        String token = JwtUtil.createToken(user.getId(), user.getUsername(), user.getRole());
        Map<String, Object> data = new HashMap<>();
        data.put("token", token);
        data.put("username", user.getUsername());
        data.put("role", user.getRole());
        return Result.ok(data);
    }
}
