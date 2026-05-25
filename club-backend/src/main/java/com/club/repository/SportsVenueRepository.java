package com.club.repository;

import com.club.entity.SportsVenue;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SportsVenueRepository extends JpaRepository<SportsVenue, Long> {
    List<SportsVenue> findBySportType(String sportType);
    List<SportsVenue> findByStatus(Integer status);
}
