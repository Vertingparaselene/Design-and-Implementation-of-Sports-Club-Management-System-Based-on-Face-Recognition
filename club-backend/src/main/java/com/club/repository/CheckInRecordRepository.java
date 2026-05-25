package com.club.repository;

import com.club.entity.CheckInRecord;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface CheckInRecordRepository extends JpaRepository<CheckInRecord, Long> {
    Page<CheckInRecord> findByMemberIdOrderByCheckInTimeDesc(Long memberId, Pageable pageable);
    List<CheckInRecord> findByCheckInTimeBetween(LocalDateTime start, LocalDateTime end);
}
