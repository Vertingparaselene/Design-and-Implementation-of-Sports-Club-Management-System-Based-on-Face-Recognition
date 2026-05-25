package com.club.service;

import com.club.common.Result;
import com.club.dto.FaceRegisterDto;

public interface FaceService {
    Result<?> registerFace(FaceRegisterDto dto);
    Result<?> detectFace(String imageBase64);
    Result<?> searchFace(String imageBase64);
    Result<?> compareFace(String faceId1, String faceId2);
    Result<?> deleteFace(String faceId);
}
