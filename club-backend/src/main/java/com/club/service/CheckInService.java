package com.club.service;

import com.club.common.Result;
import com.club.dto.CheckInDto;

public interface CheckInService {
    Result<?> checkIn(CheckInDto dto);
    Result<?> getRecords(Long memberId, Integer page, Integer size);
    Result<?> getTodayRecords();
}
