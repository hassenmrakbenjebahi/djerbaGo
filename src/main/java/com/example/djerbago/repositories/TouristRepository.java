package com.example.djerbago.repositories;

import com.example.djerbago.entities.users.Tourist;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TouristRepository extends JpaRepository<Tourist,Long> {
}
