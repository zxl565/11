package com.report.util;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;

import java.util.Date;

/**
 * JWT 工具类：登录成功后签发 Token，请求时解析并校验 Token
 */
public class JwtUtil {

    private static final String SECRET = "report-system-secret-key-2026";
    private static final long EXPIRE_MS = 24 * 60 * 60 * 1000L; // 24 小时

    /**
     * 生成 Token：把用户编号与角色写入载荷
     */
    public static String createToken(Integer userId, String username, String role) {
        Date now = new Date();
        return Jwts.builder()
                .setSubject(username)
                .claim("userId", userId)
                .claim("role", role)
                .setIssuedAt(now)
                .setExpiration(new Date(now.getTime() + EXPIRE_MS))
                .signWith(SignatureAlgorithm.HS256, SECRET)
                .compact();
    }

    /**
     * 解析 Token，返回载荷；签名错误或过期会抛出异常
     */
    public static Claims parseToken(String token) {
        return Jwts.parser()
                .setSigningKey(SECRET)
                .parseClaimsJws(token)
                .getBody();
    }
}
