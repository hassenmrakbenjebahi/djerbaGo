package com.example.djerbago.entities.users;

import com.example.djerbago.entities.Activity;
import com.example.djerbago.entities.Geocoordinates;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Set;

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

    private boolean isVerified = false;
    private Double rating = 0.0;
    private int totalReviews = 0;
    @OneToOne
    Geocoordinates geocoordinates;
    @OneToMany(mappedBy = "provider" ,cascade = CascadeType.ALL)
     Set<Activity> activities;


}
