package com.example.djerbago.repositories;

import com.example.djerbago.entities.Review;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ReviewRepository extends JpaRepository<Review, Long> {
    Page<Review> findByActivityActivityId(Long activityId, Pageable pageable);
    
    Page<Review> findByTouristUserId(Long touristId, Pageable pageable);
    
    boolean existsByTouristUserIdAndActivityActivityId(Long touristId, Long activityId);
    
    @Query("SELECT AVG(r.rating) FROM Review r WHERE r.activity.activityId = :activityId")
    Double getAverageRatingByActivityId(@Param("activityId") Long activityId);
    
    @Query("SELECT COUNT(r) FROM Review r WHERE r.activity.activityId = :activityId")
    Long countByActivityId(@Param("activityId") Long activityId);
}
