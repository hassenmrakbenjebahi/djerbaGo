package com.example.djerbago.entities;

import com.example.djerbago.entities.enumirations.ActivityCategory;
import com.example.djerbago.entities.enumirations.PricingType;
import com.example.djerbago.entities.users.Provider;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
@Entity
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Activity {
    @Id
    @GeneratedValue(strategy= GenerationType.IDENTITY)
    private long activityId;
    @Column(nullable = false)
    private String title;
    @Column(columnDefinition = "TEXT")
    private String description;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ActivityCategory category;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PricingType pricingType = PricingType.PER_PERSON;

    @Column(nullable = false)
    private Integer maxParticipantsPerUnit = 1;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal basePrice;
    @Column(length = 3)
    private String currency ="EUR";
    private Integer duration;
    private Integer maxParticipants;
    @ElementCollection
    @CollectionTable(name = "activity_images", joinColumns = @JoinColumn(name = "activity_id"))
    @Column(name = "image_url")
    private List<String> images = new ArrayList<>();
    @ElementCollection
    @CollectionTable(name = "activity_included_items", joinColumns = @JoinColumn(name = "activity_id"))
    @Column(name = "item")
    private List<String> includedItems = new ArrayList<>();
    @ElementCollection
    @CollectionTable(name = "activity_requirements", joinColumns = @JoinColumn(name = "activity_id"))
    @Column(name = "requirement")
    private List<String> requirements = new ArrayList<>();
    private Boolean isActive = true;
    private Boolean allowTimeSuggestions = false;
    private Double rating =0.0;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "provider_id", nullable = false)
    private Provider provider;
    @OneToMany(cascade = CascadeType.ALL, mappedBy = "activity")
    private Set<AvailabilitySlot> availabilitySlots;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }


}
