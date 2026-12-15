package com.example.spring_react_app.security;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.spring_react_app.repository.UserRepository;

import lombok.RequiredArgsConstructor;

/** メールアドレスで users テーブルを検索し、Spring Security に認証情報を渡す */
@Service
@RequiredArgsConstructor
public class LoginUserDetailsService implements UserDetailsService {

    private static final int NOT_DELETED = 0;

    private final UserRepository userRepository;

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        return userRepository.findByEmailAndDeleteFlg(email, NOT_DELETED)
                .map(LoginUser::from)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + email));
    }
}
