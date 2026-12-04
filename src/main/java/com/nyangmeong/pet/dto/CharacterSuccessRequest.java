package com.nyangmeong.pet.dto;

import org.springframework.web.multipart.MultipartFile;

import jakarta.validation.constraints.NotNull;

/**
 * [캐릭터 생성 성공 보고]
 * - Python AI 서버가 Java에 보냄, multipart/form-data
 * - image 512 PNG, sheet 맨몸 2×2 시트 1024 PNG, 나머지는 시트 배치값
 * - photo는 선택, 생성에 쓴 원본 사진을 무료 재생성 입력으로 남김 (jpg/png/webp)
 */
public record CharacterSuccessRequest(@NotNull MultipartFile image, @NotNull MultipartFile sheet,
        @NotNull Double scale, @NotNull Double originX, @NotNull Double originY, MultipartFile photo) {
}
