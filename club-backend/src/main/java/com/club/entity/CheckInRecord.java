package com.club.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "check_in_record")
public class CheckInRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long memberId;

    private Long activityId;

    private Long venueId;

    @Column(nullable = false)
    private LocalDateTime checkInTime;

    @Column(nullable = false, length = 20)
    private String checkType;

    private Double faceScore;

    @Column(length = 255)
    private String faceImageUrl;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createTime;

    @PrePersist
    protected void onCreate() {
        createTime = LocalDateTime.now();
        if (checkInTime == null) checkInTime = LocalDateTime.now();
        if (checkType == null) checkType = "FACE";
    }
}
