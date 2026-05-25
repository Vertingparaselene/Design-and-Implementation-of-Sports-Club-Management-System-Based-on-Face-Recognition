package com.club.controller;

import com.club.common.Result;
import com.club.dto.FaceRegisterDto;
import com.club.service.FaceService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/face")
@RequiredArgsConstructor
public class FaceController {

    private final FaceService faceService;

    @PostMapping("/register")
    public Result<?> register(@RequestBody FaceRegisterDto dto) {
        return faceService.registerFace(dto);
    }

    @PostMapping("/detect")
    public Result<?> detect(@RequestBody String imageBase64) {
        return faceService.detectFace(imageBase64);
    }

    @PostMapping("/search")
    public Result<?> search(@RequestBody Map<String, String> body) {
        return faceService.searchFace(body.get("imageBase64"));
    }

    @PostMapping("/compare")
    public Result<?> compare(@RequestParam String faceId1, @RequestParam String faceId2) {
        return faceService.compareFace(faceId1, faceId2);
    }

    @DeleteMapping("/{faceId}")
    public Result<?> delete(@PathVariable String faceId) {
        return faceService.deleteFace(faceId);
    }
}
