package com.nyangmeong.member.dto;

import org.springframework.web.multipart.MultipartFile;

import com.nyangmeong.global.aitool.AiExclude;

/**
 * [회원정보 수정 요청]
 * - multipart/form-data, 보낸 필드만 수정, mblTelno는 서비스에서 정규화/형식/중복 검사
 * - mblTelno는 AI 도구 목록에 안 실음 (휴대전화번호를 외부 AI에 보내지 않음)
 * - profilePhotoReset이 true면 기본 이미지로, profilePhoto와 함께 보내면 오류
 */
public record MemberUpdateRequest(
        @AiExclude String mblTelno,
        MultipartFile profilePhoto,
        Boolean profilePhotoReset) {
}
