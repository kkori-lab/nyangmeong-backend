package com.nyangmeong.expense.dto;

import java.time.LocalDate;
import java.util.List;

import com.nyangmeong.global.aitool.AiGenerated;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * [영수증 확인 후 저장 요청]
 * - 병원명 50자와 검진일은 모든 탭 공통
 * - idmptDmndId는 중복 클릭/재전송 방지
 * - expndPlcusNm은 가계부 사용처, 선택(비면 사용처 없이 기록)
 */
public record ReceiptSaveRequest(
        @NotBlank @Size(max = 100) @AiGenerated String idmptDmndId,
        @NotBlank @Size(max = 50) String hsptlNm,
        @NotNull LocalDate ckupYmd,
        @Size(max = 80) String expndPlcusNm,
        @NotEmpty(message = "저장할 반려동물을 1마리 이상 골라 주세요") @Valid List<ReceiptSavePetRequest> pets) {

    public String expndPlcusNmOrNull() {
        return expndPlcusNm == null || expndPlcusNm.isBlank() ? null : expndPlcusNm;
    }
}
