package com.nyangmeong.pet.domain;

/**
 * [반려동물 삭제 이벤트]
 * - PetService.deletePet이 같은 트랜잭션에서 발행, health/ai가 받아 자기 기록을 DEL_YN = 'Y'로 바꿈
 * - 받는 쪽은 BEFORE_COMMIT 또는 @EventListener, AFTER_COMMIT이면 실패해도 삭제가 커밋됨
 * - 가계부(expense)는 안 받음, 지출은 남기고 "(삭제됨)"으로 표시
 */
public record PetDeletedEvent(Long petSn) {
}
