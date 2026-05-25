package com.club.service.impl;

import com.club.common.Result;
import com.club.dto.FaceRegisterDto;
import com.club.entity.ClubMember;
import com.club.entity.FaceInfo;
import com.club.repository.ClubMemberRepository;
import com.club.repository.FaceInfoRepository;
import com.club.service.FaceService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class FaceServiceImpl implements FaceService {

    private final RestTemplate restTemplate;
    private final FaceInfoRepository faceInfoRepository;
    private final ClubMemberRepository clubMemberRepository;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Value("${face.service.base-url}")
    private String baseUrl;

    @Override
    public Result<?> registerFace(FaceRegisterDto dto) {
        try {
            Map<String, Object> body = new HashMap<>();
            body.put("member_id", String.valueOf(dto.getMemberId()));
            body.put("image_base64", dto.getImageBase64());

            String response = postJson("/face/register", body);
            JsonNode root = objectMapper.readTree(response);

            if (root.has("success") && root.get("success").asBoolean()) {
                JsonNode data = root.get("data");
                String faceId = data != null && data.has("face_id") ?
                        data.get("face_id").asText() : null;

                if (faceId != null) {
                    // 查找已存在的记录，有则更新无则插入
                    Optional<FaceInfo> existing = faceInfoRepository.findByMemberId(dto.getMemberId());
                    FaceInfo faceInfo = existing.orElseGet(FaceInfo::new);
                    faceInfo.setMemberId(dto.getMemberId());
                    faceInfo.setFaceId(faceId);
                    faceInfo.setFaceEncoding("{}");
                    faceInfo.setStatus(1);
                    faceInfoRepository.save(faceInfo);

                    // 更新会员人脸状态
                    Optional<ClubMember> memberOpt = clubMemberRepository.findById(dto.getMemberId());
                    if (memberOpt.isPresent()) {
                        ClubMember member = memberOpt.get();
                        member.setFaceRegistered(1);
                        member.setFaceId(faceId);
                        clubMemberRepository.save(member);
                    }
                }
                return Result.success(data != null ? objectMapper.treeToValue(data, Map.class) : null);
            }
            String msg = root.has("message") ? root.get("message").asText() : "人脸注册失败";
            return Result.error(msg);
        } catch (Exception e) {
            return Result.error("人脸识别服务异常: " + e.getMessage());
        }
    }

    @Override
    public Result<?> detectFace(String imageBase64) {
        try {
            Map<String, Object> body = new HashMap<>();
            body.put("image_base64", imageBase64);
            String response = postJson("/face/detect", body);
            JsonNode root = objectMapper.readTree(response);
            if (root.has("success") && root.get("success").asBoolean()) {
                return Result.success(objectMapper.treeToValue(root.get("data"), Map.class));
            }
            return Result.error("人脸检测失败");
        } catch (Exception e) {
            return Result.error("人脸识别服务异常: " + e.getMessage());
        }
    }

    @Override
    public Result<?> searchFace(String imageBase64) {
        try {
            Map<String, Object> body = new HashMap<>();
            body.put("image_base64", imageBase64);
            String response = postJson("/face/search", body);
            JsonNode root = objectMapper.readTree(response);

            if (root.has("success") && root.get("success").asBoolean()) {
                JsonNode data = root.get("data");
                Map<String, Object> result = objectMapper.treeToValue(data, Map.class);
                return Result.success(result);
            }
            String msg = root.has("message") ? root.get("message").asText() : "未识别出会员";
            return Result.error(msg);
        } catch (Exception e) {
            return Result.error("人脸识别服务异常: " + e.getMessage());
        }
    }

    @Override
    public Result<?> compareFace(String faceId1, String faceId2) {
        try {
            Map<String, Object> body = new HashMap<>();
            body.put("face_id_1", faceId1);
            body.put("face_id_2", faceId2);
            String response = postJson("/face/compare", body);
            JsonNode root = objectMapper.readTree(response);
            if (root.has("success") && root.get("success").asBoolean()) {
                return Result.success(objectMapper.treeToValue(root.get("data"), Map.class));
            }
            return Result.error("人脸比对失败");
        } catch (Exception e) {
            return Result.error("人脸识别服务异常: " + e.getMessage());
        }
    }

    @Override
    public Result<?> deleteFace(String faceId) {
        try {
            restTemplate.delete(baseUrl + "/face/" + faceId);
            // 同步删除 face_info 表记录
            faceInfoRepository.findByFaceId(faceId).ifPresent(fi -> {
                clubMemberRepository.findById(fi.getMemberId()).ifPresent(member -> {
                    member.setFaceRegistered(0);
                    member.setFaceId(null);
                    clubMemberRepository.save(member);
                });
                faceInfoRepository.delete(fi);
            });
            return Result.success();
        } catch (Exception e) {
            return Result.error("人脸识别服务异常: " + e.getMessage());
        }
    }

    private String postJson(String path, Map<String, Object> body) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<Map<String, Object>> request = new HttpEntity<>(body, headers);
        ResponseEntity<String> response = restTemplate.postForEntity(baseUrl + path, request, String.class);
        return response.getBody();
    }
}
