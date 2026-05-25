package com.club.service.impl;

import com.club.common.Result;
import com.club.dto.MemberDto;
import com.club.entity.ClubMember;
import com.club.entity.SysUser;
import com.club.repository.ClubMemberRepository;
import com.club.repository.SysUserRepository;
import com.club.service.ClubMemberService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

@Service
@RequiredArgsConstructor
public class ClubMemberServiceImpl implements ClubMemberService {

    private final ClubMemberRepository clubMemberRepository;
    private final SysUserRepository sysUserRepository;

    @Override
    public Result<?> createMember(MemberDto dto) {
        if (dto.getUserId() == null) {
            return Result.badRequest("userId is required");
        }
        if (!sysUserRepository.existsById(dto.getUserId())) {
            return Result.notFound("User not found");
        }
        Optional<ClubMember> existing = clubMemberRepository.findByUserId(dto.getUserId());
        if (existing.isPresent()) {
            return Result.error("Member already exists for this user");
        }

        ClubMember member = new ClubMember();
        member.setUserId(dto.getUserId());
        member.setMemberNo(generateMemberNo());
        member.setGender(dto.getGender());
        member.setBirthday(dto.getBirthday());
        member.setMembershipType(dto.getMemberType());
        member.setStartDate(dto.getStartDate() != null ? dto.getStartDate() : LocalDate.now());
        member.setEndDate(dto.getExpireDate() != null ? dto.getExpireDate() : LocalDate.now().plusYears(1));
        member.setEmergencyContact(dto.getEmergencyContact());
        member.setEmergencyPhone(dto.getEmergencyPhone());
        member.setRemark(dto.getRemark());
        clubMemberRepository.save(member);

        // 更新 sys_user 的姓名和手机号
        sysUserRepository.findById(dto.getUserId()).ifPresent(user -> {
            if (dto.getName() != null) user.setRealName(dto.getName());
            if (dto.getPhone() != null) user.setPhone(dto.getPhone());
            sysUserRepository.save(user);
        });

        return Result.success(toMemberVo(member));
    }

    @Override
    public Result<?> updateMember(Long id, MemberDto dto) {
        Optional<ClubMember> opt = clubMemberRepository.findById(id);
        if (opt.isEmpty()) {
            return Result.notFound("Member not found");
        }
        ClubMember member = opt.get();
        if (dto.getGender() != null) member.setGender(dto.getGender());
        if (dto.getBirthday() != null) member.setBirthday(dto.getBirthday());
        if (dto.getMemberType() != null) member.setMembershipType(dto.getMemberType());
        if (dto.getStartDate() != null) member.setStartDate(dto.getStartDate());
        if (dto.getExpireDate() != null) member.setEndDate(dto.getExpireDate());
        if (dto.getEmergencyContact() != null) member.setEmergencyContact(dto.getEmergencyContact());
        if (dto.getEmergencyPhone() != null) member.setEmergencyPhone(dto.getEmergencyPhone());
        if (dto.getRemark() != null) member.setRemark(dto.getRemark());
        clubMemberRepository.save(member);

        // 同步更新 sys_user 的姓名和手机号
        sysUserRepository.findById(member.getUserId()).ifPresent(user -> {
            if (dto.getName() != null) user.setRealName(dto.getName());
            if (dto.getPhone() != null) user.setPhone(dto.getPhone());
            sysUserRepository.save(user);
        });

        return Result.success(toMemberVo(member));
    }

    @Override
    public Result<?> deleteMember(Long id) {
        if (!clubMemberRepository.existsById(id)) {
            return Result.notFound("Member not found");
        }
        clubMemberRepository.deleteById(id);
        return Result.success();
    }

    @Override
    public Result<?> getMemberById(Long id) {
        Optional<ClubMember> opt = clubMemberRepository.findById(id);
        return opt.<Result<?>>map(m -> Result.success(toMemberVo(m)))
                .orElseGet(() -> Result.notFound("Member not found"));
    }

    @Override
    public Result<?> getMemberByUserId(Long userId) {
        Optional<ClubMember> opt = clubMemberRepository.findByUserId(userId);
        return opt.<Result<?>>map(m -> Result.success(toMemberVo(m)))
                .orElseGet(() -> Result.notFound("Member not found"));
    }

    @Override
    public Result<?> listMembers(Integer page, Integer size, String keyword) {
        Pageable pageable = PageRequest.of(page - 1, size);
        Page<ClubMember> memberPage = clubMemberRepository.findAll(pageable);

        List<Map<String, Object>> vos = memberPage.getContent().stream()
                .map(this::toMemberVo)
                .toList();

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("content", vos);
        result.put("total", memberPage.getTotalElements());
        result.put("page", memberPage.getNumber() + 1);
        result.put("size", memberPage.getSize());
        return Result.success(result);
    }

    @Override
    public Result<?> registerFace(Long memberId, String faceId) {
        Optional<ClubMember> opt = clubMemberRepository.findById(memberId);
        if (opt.isEmpty()) {
            return Result.notFound("Member not found");
        }
        ClubMember member = opt.get();
        member.setFaceRegistered(1);
        member.setFaceId(faceId);
        clubMemberRepository.save(member);
        return Result.success();
    }

    /**
     * 将 ClubMember 实体转为前端期望的 VO 格式
     */
    private Map<String, Object> toMemberVo(ClubMember m) {
        Map<String, Object> vo = new LinkedHashMap<>();
        vo.put("id", m.getId());
        vo.put("userId", m.getUserId());
        vo.put("memberNo", m.getMemberNo());
        vo.put("gender", m.getGender());
        vo.put("birthday", m.getBirthday());
        vo.put("memberType", m.getMembershipType());
        vo.put("startDate", m.getStartDate());
        vo.put("expireDate", m.getEndDate());
        vo.put("emergencyContact", m.getEmergencyContact());
        vo.put("emergencyPhone", m.getEmergencyPhone());
        vo.put("remark", m.getRemark());
        vo.put("faceRegistered", m.getFaceRegistered());
        vo.put("faceId", m.getFaceId());
        vo.put("createTime", m.getCreateTime());

        // 从 sys_user 补充姓名和手机号
        sysUserRepository.findById(m.getUserId()).ifPresent(user -> {
            vo.put("name", user.getRealName());
            vo.put("phone", user.getPhone());
        });
        if (!vo.containsKey("name")) vo.put("name", null);
        if (!vo.containsKey("phone")) vo.put("phone", null);

        return vo;
    }

    private String generateMemberNo() {
        String datePart = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        int randomNum = ThreadLocalRandom.current().nextInt(1000, 10000);
        return "M" + datePart + randomNum;
    }
}
