package com.club.repository;

import com.club.entity.FaceInfo;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface FaceInfoRepository extends JpaRepository<FaceInfo, Long> {
    Optional<FaceInfo> findByMemberId(Long memberId);
    Optional<FaceInfo> findByFaceId(String faceId);
}
