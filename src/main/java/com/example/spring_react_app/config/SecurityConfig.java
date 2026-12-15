package com.example.spring_react_app.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.logout.HttpStatusReturningLogoutSuccessHandler;

import com.example.spring_react_app.dto.UserResponse;
import com.example.spring_react_app.security.LoginUser;

import tools.jackson.databind.json.JsonMapper;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http, JsonMapper jsonMapper) throws Exception {
        http
                .authorizeHttpRequests(auth -> auth
                        // React を読み込む画面とビルド済みバンドルは未ログインでもアクセス可
                        .requestMatchers("/", "/js/dist/**", "/favicon.ico", "/error").permitAll()
                        .requestMatchers("/api/csrf").permitAll()
                        // それ以外(/api/** や static/js/src のソース等)は認証必須
                        .anyRequest().authenticated())
                // SPA 向け CSRF 設定: XSRF-TOKEN Cookie を発行し、X-XSRF-TOKEN ヘッダで検証する
                .csrf(csrf -> csrf.spa())
                // Spring Security のフォームログインを REST(JSON) 向けにカスタマイズ
                .formLogin(form -> form
                        .loginPage("/") // デフォルトのログイン画面を生成させない
                        .loginProcessingUrl("/api/login")
                        .usernameParameter("email")
                        .passwordParameter("password")
                        .successHandler(loginSuccessHandler(jsonMapper))
                        .failureHandler(loginFailureHandler())
                        .permitAll())
                .logout(logout -> logout
                        .logoutUrl("/api/logout")
                        .logoutSuccessHandler(new HttpStatusReturningLogoutSuccessHandler(HttpStatus.NO_CONTENT)))
                // 未認証で保護リソースにアクセスした場合はリダイレクトせず 401 を返す
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)));

        return http.build();
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /** ログイン成功時: 200 とログインユーザー情報(JSON)を返す */
    private AuthenticationSuccessHandler loginSuccessHandler(JsonMapper jsonMapper) {
        return (request, response, authentication) -> {
            LoginUser user = (LoginUser) authentication.getPrincipal();
            response.setStatus(HttpStatus.OK.value());
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            response.setCharacterEncoding("UTF-8");
            jsonMapper.writeValue(response.getWriter(), UserResponse.from(user));
        };
    }

    /** ログイン失敗時: 401 を返す */
    private AuthenticationFailureHandler loginFailureHandler() {
        return (request, response, exception) -> response.setStatus(HttpStatus.UNAUTHORIZED.value());
    }
}
