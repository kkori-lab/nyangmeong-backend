package com.nyangmeong.community.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * [돌봄 완료 요청]
 * - 입력 항목 없이 중복 제출 방지 ID만 받음
 */
public record CareCompletionRequestCreateRequest(
        @NotBlank @Size(max = 100) String idmptDmndId) {
}
