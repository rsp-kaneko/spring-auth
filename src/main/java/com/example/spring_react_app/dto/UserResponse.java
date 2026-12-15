package com.example.spring_react_app.dto;

import java.util.List;

import org.springframework.security.core.GrantedAuthority;

import com.example.spring_react_app.security.LoginUser;

/** フロントエンドに返すログインユーザー情報(パスワードは含めない) */
public record UserResponse(Integer id, String userName, String email, List<String> roles) {

    public static UserResponse from(LoginUser user) {
        return new UserResponse(
                user.getId(),
                user.getUserName(),
                user.getEmail(),
                user.getAuthorities().stream().map(GrantedAuthority::getAuthority).toList());
    }
}
