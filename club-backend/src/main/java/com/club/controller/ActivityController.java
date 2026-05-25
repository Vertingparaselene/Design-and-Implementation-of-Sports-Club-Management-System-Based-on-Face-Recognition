package com.club.controller;

import com.club.common.Result;
import com.club.dto.ActivityDto;
import com.club.security.JwtUtils;
import com.club.service.SportsActivityService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/activities")
@RequiredArgsConstructor
public class ActivityController {

    private final SportsActivityService sportsActivityService;
    private final JwtUtils jwtUtils;

    /** 从请求头提取当前用户ID */
    private Long getCurrentUserId(HttpServletRequest request) {
        String header = request.getHeader("Authorization");
        if (StringUtils.hasText(header) && header.startsWith("Bearer ")) {
            return jwtUtils.getUserId(header.substring(7));
        }
        return null;
    }

    @GetMapping
    public Result<?> list(@RequestParam(defaultValue = "1") Integer page,
                          @RequestParam(defaultValue = "10") Integer size,
                          @RequestParam(required = false) String sportType,
                          @RequestParam(required = false) String status) {
        return sportsActivityService.listActivities(page, size, sportType, status);
    }

    @GetMapping("/{id}")
    public Result<?> getById(@PathVariable Long id) {
        return sportsActivityService.getActivityById(id);
    }

    @PostMapping
    public Result<?> create(@RequestBody ActivityDto dto) {
        return sportsActivityService.createActivity(dto);
    }

    @PutMapping("/{id}")
    public Result<?> update(@PathVariable Long id, @RequestBody ActivityDto dto) {
        return sportsActivityService.updateActivity(id, dto);
    }

    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        return sportsActivityService.deleteActivity(id);
    }

    @PostMapping("/{id}/register")
    public Result<?> register(@PathVariable Long id, HttpServletRequest request) {
        Long userId = getCurrentUserId(request);
        if (userId == null) return Result.unauthorized("请先登录");
        return sportsActivityService.registerForActivity(id, userId);
    }

    @PostMapping("/{id}/cancel")
    public Result<?> cancelRegistration(@PathVariable Long id, HttpServletRequest request) {
        Long userId = getCurrentUserId(request);
        if (userId == null) return Result.unauthorized("请先登录");
        return sportsActivityService.cancelRegistration(id, userId);
    }
}
