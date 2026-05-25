package com.club.repository;

import com.club.entity.SysOperationLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;
import java.util.List;

public interface SysOperationLogRepository extends JpaRepository<SysOperationLog, Long> {
    Page<SysOperationLog> findByOrderByCreateTimeDesc(Pageable pageable);
    List<SysOperationLog> findByCreateTimeBetweenOrderByCreateTimeDesc(LocalDateTime start, LocalDateTime end);
}
