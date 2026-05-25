package com.club.service.impl;

import com.club.common.Result;
import com.club.dto.CheckInDto;
import com.club.entity.CheckInRecord;
import com.club.entity.ClubMember;
import com.club.repository.CheckInRecordRepository;
import com.club.repository.ClubMemberRepository;
import com.club.service.CheckInService;
import com.club.service.FaceService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;

@Service
@RequiredArgsConstructor
public class CheckInServiceImpl implements CheckInService {

    private final CheckInRecordRepository checkInRecordRepository;
    private final ClubMemberRepository clubMemberRepository;
    private final FaceService faceService;

    @Override
    @SuppressWarnings("unchecked")
    public Result<?> checkIn(CheckInDto dto) {
        Long memberId;
        Double confidence = null;
        Object faceStage = null;
        Object faceDistance = null;
        Object faceEngine = null;

        // 人脸识别签到
        if (dto.getImageBase64() != null && !dto.getImageBase64().isBlank()) {
            Result<?> searchResult = faceService.searchFace(dto.getImageBase64());
            if (searchResult.getCode() != 200) {
                return Result.error("人脸识别失败，未匹配到会员");
            }
            Map<String, Object> data = (Map<String, Object>) searchResult.getData();
            if (data == null || data.get("member_id") == null) {
                return Result.error("人脸识别失败，未匹配到会员");
            }
            memberId = Long.valueOf(data.get("member_id").toString());
            if (data.get("confidence") != null) {
                confidence = Double.valueOf(data.get("confidence").toString());
            }
            // 提取两级流水线可视化数据
            faceStage = data.get("stage");
            faceDistance = data.get("distance");
            faceEngine = data.get("engine");
        } else if (dto.getMemberId() != null) {
            // 手动签到
            memberId = dto.getMemberId();
        } else {
            return Result.error("请提供人脸图片或会员ID");
        }

        // 查询会员信息
        Optional<ClubMember> memberOpt = clubMemberRepository.findById(memberId);
        if (memberOpt.isEmpty()) {
            return Result.notFound("会员不存在");
        }
        ClubMember member = memberOpt.get();

        // 保存签到记录
        CheckInRecord record = new CheckInRecord();
        record.setMemberId(memberId);
        record.setActivityId(dto.getActivityId());
        record.setVenueId(dto.getVenueId());
        record.setCheckInTime(LocalDateTime.now());
        record.setCheckType(dto.getImageBase64() != null ? "FACE" : "MANUAL");
        record.setFaceScore(confidence);
        checkInRecordRepository.save(record);

        // 返回完整的签到结果
        Map<String, Object> result = new HashMap<>();
        result.put("recordId", record.getId());
        result.put("memberId", memberId);
        result.put("memberNo", member.getMemberNo());
        result.put("checkinTime", record.getCheckInTime().toString());
        result.put("checkType", record.getCheckType());
        result.put("confidence", confidence != null ? confidence : 0);
        if (faceStage != null) result.put("stage", faceStage);
        if (faceDistance != null) result.put("distance", faceDistance);
        if (faceEngine != null) result.put("engine", faceEngine);
        return Result.success(result);
    }

    @Override
    public Result<?> getRecords(Long memberId, Integer page, Integer size) {
        Pageable pageable = PageRequest.of(page - 1, size);
        if (memberId != null) {
            return Result.success(checkInRecordRepository.findByMemberIdOrderByCheckInTimeDesc(memberId, pageable));
        }
        return Result.success(checkInRecordRepository.findAll(pageable));
    }

    @Override
    public Result<?> getTodayRecords() {
        LocalDate today = LocalDate.now();
        LocalDateTime startOfDay = today.atStartOfDay();
        LocalDateTime endOfDay = today.atTime(LocalTime.MAX);
        List<CheckInRecord> records = checkInRecordRepository.findByCheckInTimeBetween(startOfDay, endOfDay);
        return Result.success(records);
    }
}
