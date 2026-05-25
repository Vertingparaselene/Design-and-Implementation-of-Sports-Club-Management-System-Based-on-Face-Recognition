package com.club.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ActivityDto {
    private String name;
    private Long venueId;
    private Long coachId;
    private String sportType;
    private Integer maxParticipants;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private LocalDateTime registrationDeadline;
    private String description;
}
