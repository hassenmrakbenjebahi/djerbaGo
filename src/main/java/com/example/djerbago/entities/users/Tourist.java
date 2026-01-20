package com.example.djerbago.entities.users;

import jakarta.persistence.Entity;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Tourist extends User{
    private String firstName;
    private String lastName;
    private String nationality;
    private String preferredLanguage;

}
