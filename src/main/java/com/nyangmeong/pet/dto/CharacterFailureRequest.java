package com.nyangmeong.pet.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * [캐릭터 생성 실패 보고]
 * - Python AI 서버가 Java에 보냄
 */
public record CharacterFailureRequest(@NotBlank String failRsn) {
}
