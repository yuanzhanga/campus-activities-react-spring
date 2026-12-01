package com.example.campus.venue;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface VenueRepository extends JpaRepository<VenueEntity, Long> {
    List<VenueEntity> findAllByOrderByIdAsc();
}
