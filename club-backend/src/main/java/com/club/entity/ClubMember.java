package com.club.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "club_member")
public class ClubMember {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long userId;

    @Column(nullable = false, unique = true, length = 20)
    private String memberNo;

    @Column(length = 10)
    private String gender;

    private LocalDate birthday;

    private Double height;  // 身高(cm)

    private Double weight;  // 体重(kg)

    private String fitnessGoal;  // 健身目标: WEIGHT_LOSS/MUSCLE_GAIN/FITNESS/FLEXIBILITY

    @Column(nullable = false, length = 20)
    private String membershipType;

    @Column(nullable = false)
    private LocalDate startDate;

    @Column(nullable = false)
    private LocalDate endDate;

    @Column(nullable = false)
    private Integer faceRegistered;

    @Column(length = 100)
    private String faceId;

    @Column(length = 50)
    private String emergencyContact;

    @Column(length = 20)
    private String emergencyPhone;

    @Column(length = 500)
    private String remark;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createTime;

    @Column(nullable = false)
    private LocalDateTime updateTime;

    @PrePersist
    protected void onCreate() {
        createTime = LocalDateTime.now();
        updateTime = LocalDateTime.now();
        if (faceRegistered == null) faceRegistered = 0;
    }

    @PreUpdate
    protected void onUpdate() {
        updateTime = LocalDateTime.now();
    }
}
