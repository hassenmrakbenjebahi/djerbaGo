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
    private String adress;
    //  Geocoordination , coordinates
    private Double latitude = 0.0;
    private Double longitude = 0.0;
    private boolean isVerified = false;
    private Double rating = 0.0;
    private int totalReviews = 0;


}
