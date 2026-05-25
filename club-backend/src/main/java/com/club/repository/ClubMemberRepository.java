package com.club.repository;

import com.club.entity.ClubMember;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface ClubMemberRepository extends JpaRepository<ClubMember, Long> {
    Optional<ClubMember> findByUserId(Long userId);
    Optional<ClubMember> findByMemberNo(String memberNo);
    List<ClubMember> findByFaceRegistered(Integer faceRegistered);
}
