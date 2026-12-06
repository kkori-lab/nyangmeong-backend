package com.nyangmeong.expense.dto;

import lombok.Data;

/**
 * [지출 필터 반려동물]
 * - 지금 연동된 반려동물과 내 지출이 남은 반려동물
 * - petDelYn이면 "(삭제됨)", petLinked가 false면 "(연동 해제)"
 */
@Data
public class ExpensePetOption {
    private Long petSn;
    private String petNm;
    private Boolean petDelYn;
    private Boolean petLinked;
}
