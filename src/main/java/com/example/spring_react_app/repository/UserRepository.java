package com.example.spring_react_app.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.spring_react_app.entity.User;

public interface UserRepository extends JpaRepository<User, Integer> {

    Optional<User> findByEmailAndDeleteFlg(String email, Integer deleteFlg);
}
