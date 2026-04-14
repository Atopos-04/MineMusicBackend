package com.itheima.utils;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import java.util.Date;
import java.util.Map;

public class JwtUtils {

    private static String signKey = "itheimaMusic";
    private static Long expire = 43200000L;

    /**
     * 生成 JWT 令牌
     */
    public static String generateJwt(Map<String, Object> claims){
        return Jwts.builder()
                .addClaims(claims)
                .signWith(SignatureAlgorithm.HS256, signKey)
                .setExpiration(new Date(System.currentTimeMillis() + expire))
                .compact();
    }

    /**
     * 解析 JWT 令牌
     */
    public static Claims parseJWT(String jwt){
        return Jwts.parser()
                .setSigningKey(signKey)
                .parseClaimsJws(jwt)
                .getBody();
    }

    /**
     * 新增：从 Token 中直接获取用户 ID
     * @param jwt 令牌
     * @return 用户ID (Integer)
     */
    public static Integer getUserId(String jwt) {
        Claims claims = parseJWT(jwt);
        // 注意：这里 get("id") 里的 "id" 必须和你登录时 put 进去的 key 一致
        // 如果你登录时写的是 claims.put("uid", user.getId())，这里就要写 "uid"
        return (Integer) claims.get("uid");
    }
}