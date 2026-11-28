package com.example.mentalhealth.config;

import com.example.mentalhealth.service.CustomUserDetailsService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.www.BasicAuthenticationFilter;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final CustomUserDetailsService userDetailsService;

    // 构造器注入（推荐方式）
    public SecurityConfig(CustomUserDetailsService userDetailsService) {
        this.userDetailsService = userDetailsService;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(auth -> auth
                        // 公开页面与静态资源；/counselor/{id}/schedules 是学生查看可约档期的公开页面
                        .requestMatchers("/", "/register", "/login", "/css/**", "/js/**", "/images/**",
                                "/uploads/**", "/counselors", "/counselor/*/schedules").permitAll()
                        // 文章列表/详情允许匿名浏览，收藏、点赞等写操作需要学生身份
                        .requestMatchers(HttpMethod.GET, "/articles/**").permitAll()
                        .requestMatchers("/articles/**").hasRole("STUDENT")
                        // REST API：登录相关放行，咨询师接口需咨询师身份，其余接口需要学生身份
                        .requestMatchers("/api/auth/**").permitAll()
                        .requestMatchers("/api/counselor/**").hasRole("COUNSELOR")
                        .requestMatchers("/api/admin/**").hasRole("ADMIN")
                        .requestMatchers("/api/**").hasRole("STUDENT")
                        // 角色限制
                        .requestMatchers("/student/**").hasRole("STUDENT")
                        .requestMatchers("/counselor/**").hasRole("COUNSELOR")
                        .requestMatchers("/admin/**").hasRole("ADMIN")
                        // 预约提交/取消仅学生可操作
                        .requestMatchers("/appointment/**").hasRole("STUDENT")
                        .anyRequest().authenticated()
                )
                .formLogin(form -> form
                        .loginPage("/login")
                        .successHandler((request, response, authentication) -> {
                            String role = authentication.getAuthorities().iterator().next().getAuthority();
                            if ("ROLE_COUNSELOR".equals(role)) {
                                response.sendRedirect("/counselor/dashboard");
                            } else if ("ROLE_ADMIN".equals(role)) {
                                response.sendRedirect("/admin/dashboard");
                            } else {
                                response.sendRedirect("/");
                            }
                        })
                        .permitAll()
                )
                .logout(logout -> logout
                        // 兼容 Thymeleaf 页面中已有的 GET /logout 链接（React 使用 POST /api/auth/logout）
                        .logoutRequestMatcher(request -> "GET".equalsIgnoreCase(request.getMethod())
                                && "/logout".equals(request.getRequestURI()))
                        .permitAll()
                )
                // 未登录访问 /api/** 时返回 JSON 401；已登录但角色不符时返回 JSON 403
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint((request, response, authException) -> {
                            if (request.getRequestURI().startsWith("/api/")) {
                                response.setStatus(jakarta.servlet.http.HttpServletResponse.SC_UNAUTHORIZED);
                                response.setContentType("application/json;charset=UTF-8");
                                response.getWriter().write("{\"message\":\"未登录或会话已过期\"}");
                            } else {
                                response.sendRedirect("/login");
                            }
                        })
                        .accessDeniedHandler((request, response, accessDeniedException) -> {
                            if (request.getRequestURI().startsWith("/api/")) {
                                response.setStatus(jakarta.servlet.http.HttpServletResponse.SC_FORBIDDEN);
                                response.setContentType("application/json;charset=UTF-8");
                                response.getWriter().write("{\"message\":\"没有权限执行该操作\"}");
                            } else {
                                response.sendError(jakarta.servlet.http.HttpServletResponse.SC_FORBIDDEN);
                            }
                        })
                )
                // 开启 CSRF：Token 写入可读 Cookie（XSRF-TOKEN），React 与页面内 fetch 通过 X-XSRF-TOKEN 头提交
                .csrf(csrf -> csrf
                        .csrfTokenRepository(CookieCsrfTokenRepository.withHttpOnlyFalse())
                        .csrfTokenRequestHandler(new SpaCsrfTokenRequestHandler()))
                .addFilterAfter(new CsrfCookieFilter(), BasicAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        // 使用 BCrypt 强哈希加密
        return new BCryptPasswordEncoder();
    }

    // 如果需要 AuthenticationManager 可以在控制器中注入
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authConfig) throws Exception {
        return authConfig.getAuthenticationManager();
    }
}