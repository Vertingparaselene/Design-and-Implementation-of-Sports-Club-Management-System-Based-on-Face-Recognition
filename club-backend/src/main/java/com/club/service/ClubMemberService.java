package com.club.service;

import com.club.common.Result;
import com.club.dto.MemberDto;

public interface ClubMemberService {
    Result<?> createMember(MemberDto dto);
    Result<?> updateMember(Long id, MemberDto dto);
    Result<?> deleteMember(Long id);
    Result<?> getMemberById(Long id);
    Result<?> getMemberByUserId(Long userId);
    Result<?> listMembers(Integer page, Integer size, String keyword);
    Result<?> registerFace(Long memberId, String faceId);
}
