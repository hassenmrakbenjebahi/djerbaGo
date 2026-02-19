package com.example.djerbago.services;

import com.example.djerbago.entities.users.User;
import org.springframework.security.core.userdetails.UserDetailsService;

import java.util.List;

public interface UserService {
    UserDetailsService userDetailsService();

    List<User> getAllUsers();

    void deleteUser(Long id);

    void toggleUserStatus(Long id);
}
