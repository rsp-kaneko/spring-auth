package com.example.spring_react_app.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.spring_react_app.entity.Role;

public interface RoleRepository extends JpaRepository<Role, Integer> {
    
}
