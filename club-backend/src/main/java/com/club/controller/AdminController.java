package com.club.controller;

import com.club.common.Result;
import com.club.entity.SysUser;
import com.club.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final SysUserRepository userRepository;
    private final ClubMemberRepository memberRepository;
    private final SportsVenueRepository venueRepository;
    private final SportsActivityRepository activityRepository;
    private final CheckInRecordRepository checkInRepository;
    private final SysOperationLogRepository logRepository;
    private final PasswordEncoder passwordEncoder;

    // ==================== 用户管理 ====================

    @GetMapping("/users")
    public Result<?> listUsers(@RequestParam(defaultValue = "1") Integer page,
                               @RequestParam(defaultValue = "10") Integer size) {
        return Result.success(userRepository.findAll(PageRequest.of(page - 1, size)));
    }

    @PostMapping("/users")
    public Result<?> createUser(@RequestBody SysUser newUser) {
        if (userRepository.existsByUsername(newUser.getUsername())) {
            return Result.error("用户名已存在");
        }
        newUser.setId(null);
        newUser.setPassword(passwordEncoder.encode(
                newUser.getPassword() != null ? newUser.getPassword() : "123456"));
        if (newUser.getStatus() == null) newUser.setStatus(1);
        if (newUser.getRole() == null) newUser.setRole("USER");
        userRepository.save(newUser);
        return Result.success(newUser);
    }

    @PutMapping("/users/{id}")
    public Result<?> updateUser(@PathVariable Long id, @RequestBody SysUser updated) {
        return userRepository.findById(id).map(user -> {
            if (updated.getRole() != null) user.setRole(updated.getRole());
            if (updated.getStatus() != null) user.setStatus(updated.getStatus());
            if (updated.getRealName() != null) user.setRealName(updated.getRealName());
            if (updated.getPhone() != null) user.setPhone(updated.getPhone());
            if (updated.getEmail() != null) user.setEmail(updated.getEmail());
            if (updated.getPassword() != null && !updated.getPassword().isBlank()) {
                user.setPassword(passwordEncoder.encode(updated.getPassword()));
            }
            userRepository.save(user);
            return Result.success(user);
        }).orElseGet(() -> Result.notFound("用户不存在"));
    }

    @PutMapping("/users/{id}/status")
    public Result<?> toggleUserStatus(@PathVariable Long id, @RequestBody Map<String, Integer> body) {
        return userRepository.findById(id).map(user -> {
            user.setStatus(body.getOrDefault("status", 1));
            userRepository.save(user);
            return Result.success();
        }).orElseGet(() -> Result.notFound("用户不存在"));
    }

    @DeleteMapping("/users/{id}")
    public Result<?> deleteUser(@PathVariable Long id) {
        if (!userRepository.existsById(id)) return Result.notFound("用户不存在");
        userRepository.deleteById(id);
        return Result.success();
    }

    // ==================== 操作日志 ====================

    @GetMapping("/logs")
    public Result<?> listLogs(@RequestParam(defaultValue = "1") Integer page,
                              @RequestParam(defaultValue = "15") Integer size) {
        return Result.success(logRepository.findByOrderByCreateTimeDesc(PageRequest.of(page - 1, size)));
    }

    // ==================== 数据统计 ====================

    @GetMapping("/stats")
    public Result<?> getStats() {
        Map<String, Object> stats = new HashMap<>();

        stats.put("totalMembers", memberRepository.count());
        stats.put("totalVenues", venueRepository.count());
        stats.put("totalUsers", userRepository.count());
        stats.put("totalActivities", activityRepository.count());

        // 今日签到
        LocalDateTime todayStart = LocalDateTime.of(LocalDate.now(), LocalTime.MIN);
        LocalDateTime todayEnd = LocalDateTime.of(LocalDate.now(), LocalTime.MAX);
        stats.put("todayCheckins", checkInRepository.findByCheckInTimeBetween(todayStart, todayEnd).size());

        // 进行中的活动
        stats.put("ongoingActivities", activityRepository.findByStatus("ONGOING",
                PageRequest.of(0, 100)).getTotalElements());

        // 即将开始的活动
        stats.put("upcomingActivities", activityRepository.findByStatus("UPCOMING",
                PageRequest.of(0, 100)).getTotalElements());

        // 本月新增会员
        LocalDateTime monthStart = LocalDateTime.of(LocalDate.now().withDayOfMonth(1), LocalTime.MIN);
        stats.put("newMembersThisMonth", memberRepository.findAll().stream()
                .filter(m -> m.getCreateTime() != null && m.getCreateTime().isAfter(monthStart))
                .count());

        return Result.success(stats);
    }
}
