package com.example.djerbago.entities.users;

import com.example.djerbago.entities.enumirations.UserRole;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class User {
    @Id
    @GeneratedValue(strategy= GenerationType.IDENTITY)
    private long userId;
    private String email;
    @Enumerated(EnumType.STRING)
    private UserRole role;
    private String password;
    private String countryCode;
    private String phoneNumber;
}
