package com.example.djerbago.entities;

import com.example.djerbago.entities.enumirations.ActivityCategory;
import com.example.djerbago.entities.users.Provider;
import jakarta.persistence.*;

import java.util.Currency;
import java.util.List;
import java.util.Set;

@Entity
public class Activity {
    @Id
    @GeneratedValue(strategy= GenerationType.IDENTITY)
    private long activityId;
    private String title;
    private String description;
    @Enumerated(EnumType.STRING)
    private ActivityCategory category;
    private Double basePrice;
    private Currency currency;
    private Integer duration;
    private Integer maxParticipants;
    private List<String> images;
    private List<String> includedItems;
    private List<String> requirements;
    private Boolean isActive;
    private Double rating;
    @ManyToOne
    private Provider provider;
    @OneToMany(cascade = CascadeType.ALL, mappedBy = "activity")
    private Set<AvailabilitySlot> availabilitySlots;

}
