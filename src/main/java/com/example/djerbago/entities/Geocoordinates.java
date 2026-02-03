package com.example.djerbago.entities;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
@Entity
public class Geocoordinates {
    @Id
    @GeneratedValue(strategy= GenerationType.IDENTITY)
    private long geoId;
    private double latitude;
    private double longitude;
}
