package com.nyangmeong.pet.dto;

/**
 * [캐릭터 무료 재생성 작업 요약]
 * - 관리자 1:1 문의 상세의 재생성 상태와 실패 뒤 재시도 판단
 */
public record CharacterRegenJobSummary(Long charCrtJobSn, String crtJobSttsCd, boolean inProgress, boolean failed) {
}
