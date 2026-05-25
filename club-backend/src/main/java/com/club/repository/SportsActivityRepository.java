package com.club.repository;

import com.club.entity.SportsActivity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.time.LocalDateTime;
import java.util.List;

public interface SportsActivityRepository extends JpaRepository<SportsActivity, Long>, JpaSpecificationExecutor<SportsActivity> {
    List<SportsActivity> findBySportType(String sportType);
    Page<SportsActivity> findByStatus(String status, Pageable pageable);
    Page<SportsActivity> findBySportTypeAndStatus(String sportType, String status, Pageable pageable);
    Page<SportsActivity> findBySportType(String sportType, Pageable pageable);
    List<SportsActivity> findByStartTimeBetween(LocalDateTime start, LocalDateTime end);
}
