package cn.xiangxiang.cocooshop.admin.config;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

/**
 * JWT 工具类：生成、解析、验证令牌
 */
@Component
public class JwtComponent {
    // ========== 核心配置（建议配置在application.yml，而非硬编码） ==========
    // JWT 签名密钥（生产环境需≥32位，存储在配置中心/环境变量）
    @Value("${jwt.secret:CoCooShopAdmin2025SecretKey1234567890}")
    private String secret;

    // 令牌过期时间（2小时，单位：毫秒）
    @Value("${jwt.expiration:7200000}")
    private long expiration;

    // ========== 核心方法1：生成JWT令牌（登录成功后调用） ==========
    /**
     * 根据用户信息生成令牌
     * @param userDetails Spring Security的用户详情（包含用户名、角色）
     * @return JWT令牌（格式：eyJhbGciOiJIUzI1NiJ9.xxx.xxx）
     */
    public String generateToken(UserDetails userDetails) {
        // 1. 自定义Claims（令牌中携带的额外信息，如角色、用户ID）
        Map<String, Object> claims = new HashMap<>();
        claims.put("roles", userDetails.getAuthorities()); // 存入用户角色
        claims.put("username", userDetails.getUsername()); // 存入用户名

        // 2. 生成令牌
        return createToken(claims, userDetails.getUsername());
    }

    // 内部方法：创建令牌（核心逻辑）
    private String createToken(Map<String, Object> claims, String subject) {
        // 生成签名密钥（必须与验证时的密钥一致）
        SecretKey key = Keys.hmacShaKeyFor(secret.getBytes());

        // 构建JWT令牌
        return Jwts.builder()
                .setClaims(claims) // 设置自定义Claims
                .setSubject(subject) // 设置主题（通常是用户名）
                .setIssuedAt(new Date(System.currentTimeMillis())) // 设置签发时间
                .setExpiration(new Date(System.currentTimeMillis() + expiration)) // 设置过期时间
                .signWith(key) // 使用HMAC-SHA256签名
                .compact(); // 生成最终令牌
    }

    // ========== 核心方法2：解析令牌，提取用户名 ==========
    /**
     * 从令牌中提取用户名（主题）
     * @param token JWT令牌
     * @return 用户名
     */
    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    // ========== 核心方法3：验证令牌是否有效 ==========
    /**
     * 验证令牌是否合法（签名正确 + 未过期 + 用户名匹配）
     * @param token JWT令牌
     * @param userDetails 数据库中的用户信息
     * @return true=有效，false=无效
     */
    public boolean validateToken(String token, UserDetails userDetails) {
        final String username = extractUsername(token);
        // 验证逻辑：用户名匹配 + 令牌未过期
        return username.equals(userDetails.getUsername()) && !isTokenExpired(token);
    }

    // ========== 辅助方法 ==========
    // 提取令牌中的过期时间
    private Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

    // 检查令牌是否过期
    public boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }

    // 通用方法：提取令牌中的任意Claims（简化代码）
    private <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    // 解析令牌中的所有Claims（核心：验证签名是否正确）
    private Claims extractAllClaims(String token) {
        SecretKey key = Keys.hmacShaKeyFor(secret.getBytes());
        // 解析令牌（若签名错误/令牌篡改，会抛出异常）
        return Jwts.parserBuilder()
                .setSigningKey(key) // 设置签名密钥
                .build()
                .parseClaimsJws(token) // 解析令牌
                .getBody(); // 获取所有Claims
    }
}