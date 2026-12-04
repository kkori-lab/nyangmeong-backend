package com.nyangmeong.member.domain;

/**
 * [회원 파기 이벤트]
 * - 파기 성공과 같은 트랜잭션에서 발행, 위층(pet 등)이 받아 그 회원의 기록 삭제
 * - 받는 쪽은 @EventListener 또는 BEFORE_COMMIT, AFTER_COMMIT이면 실패해도 파기는 커밋돼 기록이 남음
 */
public record MemberPurgedEvent(Long mbrSn) {
}
