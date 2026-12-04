package com.nyangmeong.pet.domain;

import java.time.LocalDate;

/**
 * [반려동물 등록 이벤트]
 * - PetService.createPet이 같은 트랜잭션에서 발행, 커밋 뒤 받아 그날 케어미션 출제
 * - AFTER_COMMIT으로 받음, 미션 출제가 실패해도 등록은 성공 (못 채운 미션은 다음 정각 배치가 채움)
 */
public record PetCreatedEvent(Long petSn, LocalDate msnCrtrYmd) {
}
