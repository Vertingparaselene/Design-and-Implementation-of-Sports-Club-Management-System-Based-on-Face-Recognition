package com.club.service;

import com.club.common.Result;
import com.club.dto.ActivityDto;

public interface SportsActivityService {
    Result<?> createActivity(ActivityDto dto);
    Result<?> updateActivity(Long id, ActivityDto dto);
    Result<?> deleteActivity(Long id);
    Result<?> getActivityById(Long id);
    Result<?> listActivities(Integer page, Integer size, String sportType, String status);
    Result<?> registerForActivity(Long activityId, Long userId);
    Result<?> cancelRegistration(Long activityId, Long userId);
}
