package com.club.dto;

import lombok.Data;

@Data
public class CheckInDto {
    private Long memberId;
    private Long activityId;
    private Long venueId;
    private String imageBase64;
}
