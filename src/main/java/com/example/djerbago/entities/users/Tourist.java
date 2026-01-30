package com.example.djerbago.entities.users;

import jakarta.persistence.Entity;
import lombok.*;

@Entity
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Tourist extends User{
    private String firstName;
    private String lastName;
    private String email;
    private String password;
    private String nationality;
    private String phoneNumber;
    private String preferredLanguage;

}
