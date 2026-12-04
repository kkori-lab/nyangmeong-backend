package com.nyangmeong.health.dto;

import java.time.LocalDate;

/**
 * [영수증 검진기록 생성 값]
 * - 영수증 확인 후 저장(expense)이 반려동물마다 넘기는 값
 * - schdlSn이 있으면 그 일정을 검진일로 옮겨 연결, 없으면 같은 날 병원 일정에 연결, 그것도 없으면 새로 만듦
 */
public record ReceiptCheckupCommand(Long recptSn, LocalDate ckupYmd, String hsptlNm, String ckupTypeCd,
        String ckupCn, String ckupMemoCn, Long schdlSn) {
}
