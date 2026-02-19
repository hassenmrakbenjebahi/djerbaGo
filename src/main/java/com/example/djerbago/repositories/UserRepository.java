package com.example.djerbago.repositories;

import com.example.djerbago.entities.enumirations.USERROLE;
import com.example.djerbago.entities.users.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    long countByRole(USERROLE role);
}
