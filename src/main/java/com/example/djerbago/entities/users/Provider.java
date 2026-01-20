package com.example.djerbago.entities.users;

import jakarta.persistence.Entity;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Provider extends User{
    private String businessName;
    private String licenseNumber;
   // waiting location class
    // private Location adress;
    // waitin Geocoordination
    // private Geocoordination coordinates;
    private boolean isVerified = false;
    private Double rating = 0.0;
    private int totalReviews = 0;


}
