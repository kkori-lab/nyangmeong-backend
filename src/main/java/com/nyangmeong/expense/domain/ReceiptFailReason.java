package com.nyangmeong.expense.domain;

/**
 * [영수증 일시 오류 사유]
 * - 공통코드 없음, 이름을 RECPT_STTS_HSTRY.CHG_RSN에 저장
 * - 화면 문구는 2종으로 갈림
 */
public enum ReceiptFailReason {
    TIMEOUT,
    API_ERROR
}
