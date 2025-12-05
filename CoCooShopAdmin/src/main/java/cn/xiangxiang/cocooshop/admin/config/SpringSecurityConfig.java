package cn.xiangxiang.cocooshop.admin.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity // 启用spring security
public class SpringSecurityConfig {
    // 注入 JWT 过滤器（后续实现）
    private final JwtAuthenticationFilter jwtAuthFilter;

    public SpringSecurityConfig(JwtAuthenticationFilter jwtAuthFilter) {
        this.jwtAuthFilter = jwtAuthFilter;
    }

    // 1. 配置请求授权规则
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // 关闭 CSRF（前后端分离，使用 JWT 无需 CSRF）
                .csrf().disable()
                // 配置请求权限：白名单/需要认证/需要特定角色
                .authorizeHttpRequests(auth -> auth
                        // 登录接口白名单
                        .antMatchers("/api/admin/login").permitAll()
                        // 静态资源白名单
                        .antMatchers("/static/**", "/swagger-ui/**").permitAll()
                        // 管理员接口需要 ADMIN 角色
                        .antMatchers("/api/admin/**").hasRole("ADMIN")
                        // 运营接口需要 OPERATOR 角色
                        .antMatchers("/api/operator/**").hasRole("OPERATOR")
                        // 其他所有请求需要认证
                        .anyRequest().authenticated()
                )
                // 无状态会话（JWT 模式）
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )
                // 异常处理（自定义 401/403 响应）
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint((request, response, authException) -> {
                            response.setContentType("application/json;charset=UTF-8");
                            response.getWriter().write("{\"code\":401,\"msg\":\"未登录或令牌过期\"}");
                        })
                        .accessDeniedHandler((request, response, accessDeniedException) -> {
                            response.setContentType("application/json;charset=UTF-8");
                            response.getWriter().write("{\"code\":403,\"msg\":\"无权限访问\"}");
                        })
                )
                // 添加 JWT 过滤器（在用户名密码过滤器之前）
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    // 3. 认证管理器（用于手动触发认证）
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

}
