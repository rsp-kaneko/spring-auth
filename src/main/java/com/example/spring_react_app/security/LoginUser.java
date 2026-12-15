package com.example.spring_react_app.security;

import java.util.Collection;
import java.util.List;

import org.springframework.security.core.CredentialsContainer;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import com.example.spring_react_app.entity.User;

import lombok.Getter;

/**
 * Spring Security が扱うログインユーザー。
 * セッションに保存されるため、エンティティそのものではなく必要な値だけを保持する。
 */
@Getter
public class LoginUser implements UserDetails, CredentialsContainer {

    private final Integer id;
    private final String userName;
    private final String email;
    private String password;
    private final List<GrantedAuthority> authorities;

    private LoginUser(Integer id, String userName, String email, String password,
            List<GrantedAuthority> authorities) {
        this.id = id;
        this.userName = userName;
        this.email = email;
        this.password = password;
        this.authorities = authorities;
    }

    public static LoginUser from(User user) {
        String roleName = user.getRole().getRoleName();
        return new LoginUser(
            user.getId(),
            user.getUserName(),
            user.getEmail(),
            user.getPassword(),
            List.of(new SimpleGrantedAuthority(roleName))
        );
    }

    /**
     * 表示用のユーザー名。
     * getUsername() と大文字小文字違いのため Lombok では生成されず、明示的に定義している。
     */
    public String getUserName() {
        return userName;
    }

    /** ログイン ID はメールアドレス */
    @Override
    public String getUsername() {
        return email;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    /** 認証後にパスワードハッシュをメモリ(セッション)から消去する */
    @Override
    public void eraseCredentials() {
        this.password = null;
    }
}
