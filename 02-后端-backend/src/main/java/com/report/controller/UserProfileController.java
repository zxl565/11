package com.report.controller;

import com.report.annotation.OperLog;
import com.report.common.Result;
import com.report.entity.User;
import com.report.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.util.DigestUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 个人中心接口：资料查询/修改、头像上传、修改密码（M1）
 */
@RestController
@RequestMapping("/api/user")
public class UserProfileController {

    /** 头像大小上限 5MB */
    private static final long AVATAR_MAX_SIZE = 5 * 1024 * 1024L;
    /** 允许的图片扩展名 */
    private static final List<String> AVATAR_EXT = Arrays.asList(".jpg", ".jpeg", ".png", ".gif", ".webp");

    @Resource
    private UserMapper userMapper;

    @Value("${report.upload.dir}")
    private String uploadDir;

    /**
     * 个人资料查询
     * 路径：GET /api/user/profile
     */
    @GetMapping("/profile")
    public Result<Map<String, Object>> profile(HttpServletRequest request) {
        Integer userId = (Integer) request.getAttribute("userId");
        if (userId == null) {
            return Result.fail(401, "未登录或 Token 无效");
        }
        User user = userMapper.findById(userId);
        if (user == null) {
            return Result.fail(404, "用户不存在");
        }
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("id", user.getId());
        data.put("username", user.getUsername());
        data.put("role", user.getRole());
        data.put("email", user.getEmail());
        data.put("avatar", user.getAvatar());
        data.put("status", user.getStatus());
        data.put("createTime", user.getCreateTime());
        data.put("updateTime", user.getUpdateTime());
        return Result.ok(data);
    }

    /**
     * 修改个人资料
     * 路径：PUT /api/user/profile
     * 参数：{ "email": "xxx@example.com" }
     */
    @PutMapping("/profile")
    public Result<Void> updateProfile(@RequestBody Map<String, String> body, HttpServletRequest request) {
        Integer userId = (Integer) request.getAttribute("userId");
        if (userId == null) {
            return Result.fail(401, "未登录或 Token 无效");
        }
        String email = body.get("email");
        if (email == null || email.trim().isEmpty()) {
            return Result.fail(400, "邮箱不能为空");
        }
        email = email.trim();
        if (email.length() > 100) {
            return Result.fail(400, "邮箱长度不能超过 100");
        }
        if (!email.matches("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
            return Result.fail(400, "邮箱格式不正确");
        }
        userMapper.updateProfile(userId, email);
        return Result.ok();
    }

    /**
     * 头像上传
     * 路径：POST /api/user/avatar（multipart/form-data，字段名 file）
     * 校验：大小 <=5MB、Content-Type 为 image/*、扩展名白名单
     */
    @OperLog(value = "上传头像")
    @PostMapping(value = "/avatar", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Result<Map<String, String>> uploadAvatar(@RequestParam("file") MultipartFile file,
                                                    HttpServletRequest request) {
        Integer userId = (Integer) request.getAttribute("userId");
        if (userId == null) {
            return Result.fail(401, "未登录或 Token 无效");
        }
        if (file == null || file.isEmpty()) {
            return Result.fail(400, "请选择要上传的头像图片");
        }
        if (file.getSize() > AVATAR_MAX_SIZE) {
            return Result.fail(400, "头像图片不能超过 5MB");
        }
        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            return Result.fail(400, "只允许上传图片文件");
        }
        String original = file.getOriginalFilename();
        String ext = "";
        if (original != null && original.contains(".")) {
            ext = original.substring(original.lastIndexOf(".")).toLowerCase();
        }
        if (!AVATAR_EXT.contains(ext)) {
            return Result.fail(400, "仅支持 jpg/jpeg/png/gif/webp 格式");
        }

        try {
            File dir = new File(uploadDir, "avatar");
            if (!dir.isAbsolute()) {
                dir = new File(System.getProperty("user.dir"), new File(uploadDir, "avatar").getPath());
            }
            if (!dir.exists()) {
                dir.mkdirs();
            }
            String fileName = UUID.randomUUID().toString().replace("-", "") + ext;
            file.transferTo(new File(dir.getAbsoluteFile(), fileName));

            String avatarUrl = "/uploads/avatar/" + fileName;
            userMapper.updateAvatar(userId, avatarUrl);

            Map<String, String> data = new HashMap<>();
            data.put("avatar", avatarUrl);
            return Result.ok(data);
        } catch (Exception e) {
            return Result.fail(500, "头像上传失败：" + e.getMessage());
        }
    }

    /**
     * 修改密码
     * 路径：PUT /api/user/password
     * 参数：{ "oldPassword": "123456", "newPassword": "abc123456" }
     */
    @OperLog(value = "修改密码", saveParams = false)
    @PutMapping("/password")
    public Result<Void> updatePassword(@RequestBody Map<String, String> body, HttpServletRequest request) {
        Integer userId = (Integer) request.getAttribute("userId");
        if (userId == null) {
            return Result.fail(401, "未登录或 Token 无效");
        }
        String oldPassword = body.get("oldPassword");
        String newPassword = body.get("newPassword");
        if (oldPassword == null || oldPassword.trim().isEmpty()
                || newPassword == null || newPassword.trim().isEmpty()) {
            return Result.fail(400, "原密码和新密码不能为空");
        }
        if (newPassword.length() < 6 || newPassword.length() > 20) {
            return Result.fail(400, "新密码长度需为 6-20 位");
        }
        if (oldPassword.equals(newPassword)) {
            return Result.fail(400, "新密码不能与原密码相同");
        }

        // 校验原密码：与库中 MD5 比对
        String stored = userMapper.findPasswordById(userId);
        String oldMd5 = DigestUtils.md5DigestAsHex(oldPassword.getBytes(StandardCharsets.UTF_8));
        if (stored == null || !oldMd5.equals(stored)) {
            return Result.fail(400, "原密码错误");
        }

        String newMd5 = DigestUtils.md5DigestAsHex(newPassword.getBytes(StandardCharsets.UTF_8));
        userMapper.updatePassword(userId, newMd5);
        return Result.ok();
    }
}
