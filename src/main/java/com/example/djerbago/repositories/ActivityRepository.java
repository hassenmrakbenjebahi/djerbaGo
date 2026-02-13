package com.example.djerbago.repositories;

import com.example.djerbago.entities.Activity;
import com.example.djerbago.entities.enumirations.ActivityCategory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ActivityRepository extends JpaRepository<Activity, Long> {
    // Find by provider
    List<Activity> findByProviderUserId(Long providerId);

    Page<Activity> findByProviderUserId(Long providerId, Pageable pageable);

    // Find active activities
    Page<Activity> findByIsActiveTrue(Pageable pageable);

    // Find by category
    Page<Activity> findByCategoryAndIsActiveTrue(ActivityCategory category, Pageable pageable);

    // Search by title or description
    @Query("SELECT a FROM Activity a WHERE a.isActive = true AND " +
           "(LOWER(a.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(a.description) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    Page<Activity> search(@Param("keyword") String keyword, Pageable pageable);

    // Find by price range
    @Query("SELECT a FROM Activity a WHERE a.isActive = true AND a.basePrice BETWEEN :minPrice AND :maxPrice")
    Page<Activity> findByPriceRange(
            @Param("minPrice") Double minPrice,
            @Param("maxPrice") Double maxPrice,
            Pageable pageable
    );

    // Find activity with provider
    @Query("SELECT a FROM Activity a JOIN FETCH a.provider WHERE a.activityId = :id")
    Optional<Activity> findByIdWithProvider(@Param("id") Long id);

    // Check if provider owns activity
    boolean existsByActivityIdAndProviderUserId(Long activityId, Long providerId);
}
