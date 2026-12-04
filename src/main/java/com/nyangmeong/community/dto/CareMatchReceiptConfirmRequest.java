package com.nyangmeong.community.dto;

import jakarta.validation.constraints.NotNull;

/**
 * [비용 수령 확인]
 * - rcvYn이 false면 돌봄 완료 상태 유지
 */
public record CareMatchReceiptConfirmRequest(@NotNull Boolean rcvYn) {
}
