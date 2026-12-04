package com.nyangmeong.auth.dto;

/**
 * [보안코드 응답]
 * - captchaImg는 PNG를 Base64로 담은 data URI, 코드 원문은 안 줌
 */
public record CaptchaResponse(String captchaImg) {
}
