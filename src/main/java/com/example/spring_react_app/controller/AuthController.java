package com.example.spring_react_app.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.spring_react_app.dto.UserResponse;
import com.example.spring_react_app.security.LoginUser;

@RestController
@RequestMapping("/api")
public class AuthController {

    /**
     * CSRF トークンを(再)発行させる。トークン自体は XSRF-TOKEN Cookie で返る。
     * ログイン・ログアウト時にトークンが破棄されるため、フロントは Cookie が無いときにこれを呼ぶ。
     */
    @GetMapping("/csrf")
    public ResponseEntity<Void> csrf(CsrfToken csrfToken) {
        csrfToken.getToken(); // 遅延生成されるトークンを読み込み、Cookie に書き出させる
        return ResponseEntity.noContent().build();
    }

    /** ログイン中のユーザー情報。未ログインなら Spring Security が 401 を返す */
    @GetMapping("/me")
    public UserResponse me(@AuthenticationPrincipal LoginUser loginUser) {
        return UserResponse.from(loginUser);
    }
}
