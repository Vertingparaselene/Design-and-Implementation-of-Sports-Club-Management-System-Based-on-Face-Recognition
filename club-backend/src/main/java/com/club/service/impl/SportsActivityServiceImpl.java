package com.club.service.impl;

import com.club.common.Result;
import com.club.dto.ActivityDto;
import com.club.entity.ClubMember;
import com.club.entity.SportsActivity;
import com.club.repository.ClubMemberRepository;
import com.club.repository.SportsActivityRepository;
import com.club.service.SportsActivityService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@RequiredArgsConstructor
public class SportsActivityServiceImpl implements SportsActivityService {

    private final SportsActivityRepository sportsActivityRepository;
    private final ClubMemberRepository clubMemberRepository;

    // 场馆名称映射
    private static final Map<Long, String> VENUE_NAMES = Map.of(
        1L, "篮球馆 A", 2L, "游泳馆", 3L, "网球馆",
        4L, "综合健身房", 5L, "羽毛球馆", 6L, "足球场"
    );

    @Override
    public Result<?> createActivity(ActivityDto dto) {
        SportsActivity activity = new SportsActivity();
        activity.setName(dto.getName());
        activity.setVenueId(dto.getVenueId());
        activity.setCoachId(dto.getCoachId());
        activity.setSportType(dto.getSportType());
        activity.setMaxParticipants(dto.getMaxParticipants() != null ? dto.getMaxParticipants() : 20);
        activity.setStartTime(dto.getStartTime());
        activity.setEndTime(dto.getEndTime());
        activity.setRegistrationDeadline(dto.getRegistrationDeadline());
        activity.setDescription(dto.getDescription());
        sportsActivityRepository.save(activity);
        return Result.success(toActivityVo(activity));
    }

    @Override
    public Result<?> updateActivity(Long id, ActivityDto dto) {
        Optional<SportsActivity> opt = sportsActivityRepository.findById(id);
        if (opt.isEmpty()) {
            return Result.notFound("Activity not found");
        }
        SportsActivity activity = opt.get();
        if (dto.getName() != null) activity.setName(dto.getName());
        if (dto.getVenueId() != null) activity.setVenueId(dto.getVenueId());
        if (dto.getCoachId() != null) activity.setCoachId(dto.getCoachId());
        if (dto.getSportType() != null) activity.setSportType(dto.getSportType());
        if (dto.getMaxParticipants() != null) activity.setMaxParticipants(dto.getMaxParticipants());
        if (dto.getStartTime() != null) activity.setStartTime(dto.getStartTime());
        if (dto.getEndTime() != null) activity.setEndTime(dto.getEndTime());
        if (dto.getRegistrationDeadline() != null) activity.setRegistrationDeadline(dto.getRegistrationDeadline());
        if (dto.getDescription() != null) activity.setDescription(dto.getDescription());
        sportsActivityRepository.save(activity);
        return Result.success(toActivityVo(activity));
    }

    @Override
    public Result<?> deleteActivity(Long id) {
        if (!sportsActivityRepository.existsById(id)) {
            return Result.notFound("Activity not found");
        }
        sportsActivityRepository.deleteById(id);
        return Result.success();
    }

    @Override
    public Result<?> getActivityById(Long id) {
        Optional<SportsActivity> opt = sportsActivityRepository.findById(id);
        return opt.<Result<?>>map(a -> Result.success(toActivityVo(a)))
                .orElseGet(() -> Result.notFound("Activity not found"));
    }

    @Override
    public Result<?> listActivities(Integer page, Integer size, String sportType, String status) {
        Pageable pageable = PageRequest.of(page - 1, size);
        Page<SportsActivity> activityPage;

        boolean hasSport = sportType != null && !sportType.isBlank();
        boolean hasStatus = status != null && !status.isBlank();

        if (hasSport && hasStatus) {
            activityPage = sportsActivityRepository.findBySportTypeAndStatus(sportType, status, pageable);
        } else if (hasSport) {
            activityPage = sportsActivityRepository.findBySportType(sportType, pageable);
        } else if (hasStatus) {
            activityPage = sportsActivityRepository.findByStatus(status, pageable);
        } else {
            activityPage = sportsActivityRepository.findAll(pageable);
        }

        List<Map<String, Object>> vos = activityPage.getContent().stream()
                .map(this::toActivityVo)
                .toList();

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("content", vos);
        result.put("totalElements", activityPage.getTotalElements());
        result.put("totalPages", activityPage.getTotalPages());
        result.put("number", activityPage.getNumber());
        result.put("size", activityPage.getSize());
        return Result.success(result);
    }

    @Override
    public Result<?> registerForActivity(Long activityId, Long userId) {
        Optional<SportsActivity> opt = sportsActivityRepository.findById(activityId);
        if (opt.isEmpty()) return Result.notFound("活动不存在");

        Optional<ClubMember> memberOpt = clubMemberRepository.findByUserId(userId);
        if (memberOpt.isEmpty()) return Result.error("请先完善会员信息");

        SportsActivity activity = opt.get();
        if (activity.getCurrentParticipants() >= activity.getMaxParticipants()) {
            return Result.error("活动报名已满");
        }
        activity.setCurrentParticipants(activity.getCurrentParticipants() + 1);
        sportsActivityRepository.save(activity);
        return Result.success();
    }

    @Override
    public Result<?> cancelRegistration(Long activityId, Long userId) {
        Optional<SportsActivity> opt = sportsActivityRepository.findById(activityId);
        if (opt.isEmpty()) return Result.notFound("活动不存在");

        Optional<ClubMember> memberOpt = clubMemberRepository.findByUserId(userId);
        if (memberOpt.isEmpty()) return Result.error("请先完善会员信息");

        SportsActivity activity = opt.get();
        if (activity.getCurrentParticipants() > 0) {
            activity.setCurrentParticipants(activity.getCurrentParticipants() - 1);
            sportsActivityRepository.save(activity);
        }
        return Result.success();
    }

    private Map<String, Object> toActivityVo(SportsActivity a) {
        Map<String, Object> vo = new LinkedHashMap<>();
        vo.put("id", a.getId());
        vo.put("name", a.getName());
        vo.put("sportType", a.getSportType());
        vo.put("venueId", a.getVenueId());
        vo.put("venueName", VENUE_NAMES.getOrDefault(a.getVenueId(), "未知场馆"));
        vo.put("coachId", a.getCoachId());
        vo.put("maxParticipants", a.getMaxParticipants());
        vo.put("currentParticipants", a.getCurrentParticipants());
        vo.put("startTime", a.getStartTime() != null ? a.getStartTime().toString() : null);
        vo.put("endTime", a.getEndTime() != null ? a.getEndTime().toString() : null);
        vo.put("status", a.getStatus());
        vo.put("description", a.getDescription());
        vo.put("createTime", a.getCreateTime() != null ? a.getCreateTime().toString() : null);
        return vo;
    }
}
