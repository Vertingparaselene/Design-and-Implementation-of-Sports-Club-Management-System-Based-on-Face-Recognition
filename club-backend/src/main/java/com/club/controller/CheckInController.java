package com.club.controller;

import com.club.common.Result;
import com.club.dto.CheckInDto;
import com.club.service.CheckInService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/checkin")
@RequiredArgsConstructor
public class CheckInController {

    private final CheckInService checkInService;

    @PostMapping
    public Result<?> checkIn(@RequestBody CheckInDto dto) {
        return checkInService.checkIn(dto);
    }

    @GetMapping("/records")
    public Result<?> getRecords(@RequestParam(required = false) Long memberId,
                                @RequestParam(defaultValue = "1") Integer page,
                                @RequestParam(defaultValue = "10") Integer size) {
        return checkInService.getRecords(memberId, page, size);
    }

    @GetMapping("/today")
    public Result<?> getTodayRecords() {
        return checkInService.getTodayRecords();
    }
}
