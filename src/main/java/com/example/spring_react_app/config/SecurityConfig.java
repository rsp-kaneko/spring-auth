package com.example.spring_react_app.config;

import java.time.Duration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseCookie;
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

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import tools.jackson.databind.json.JsonMapper;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    /** セッション Cookie 名(サーブレットコンテナのデフォルト) */
    private static final String SESSION_COOKIE = "JSESSIONID";

    /** 「ログイン状態を保持する」のリクエストパラメータ名 */
    private static final String REMEMBER_ME_PARAMETER = "rememberMe";

    /** ログイン状態を保持する期間 */
    private static final Duration REMEMBER_ME_DURATION = Duration.ofDays(30);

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
                        // 期限付きの JSESSIONID Cookie もブラウザから削除する
                        .deleteCookies(SESSION_COOKIE)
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
            if (Boolean.parseBoolean(request.getParameter(REMEMBER_ME_PARAMETER))) {
                keepSessionAfterBrowserClose(request, response);
            }
            response.setStatus(HttpStatus.OK.value());
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            response.setCharacterEncoding("UTF-8");
            jsonMapper.writeValue(response.getWriter(), UserResponse.from(user));
        };
    }

    /**
     * ブラウザを閉じてもログイン状態が残るようにする。
     * - サーバー側: セッションの無操作タイムアウトを保持期間まで延長
     * - ブラウザ側: JSESSIONID Cookie に Max-Age を付けて再発行(デフォルトはブラウザ終了で消えるセッション Cookie)
     * ※ セッションはサーバーのメモリ上にあるため、サーバー再起動時はログアウト状態になる
     */
    private void keepSessionAfterBrowserClose(HttpServletRequest request, HttpServletResponse response) {
        HttpSession session = request.getSession();
        session.setMaxInactiveInterval((int) REMEMBER_ME_DURATION.toSeconds());

        String contextPath = request.getContextPath();
        ResponseCookie cookie = ResponseCookie.from(SESSION_COOKIE, session.getId())
                .path(contextPath.isEmpty() ? "/" : contextPath)
                .maxAge(REMEMBER_ME_DURATION)
                .httpOnly(true)
                .secure(request.isSecure())
                .sameSite("Lax")
                .build();
        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
    }

    /** ログイン失敗時: 401 を返す */
    private AuthenticationFailureHandler loginFailureHandler() {
        return (request, response, exception) -> response.setStatus(HttpStatus.UNAUTHORIZED.value());
    }
}
