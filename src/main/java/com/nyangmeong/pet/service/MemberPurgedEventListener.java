package com.nyangmeong.pet.service;

import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import com.nyangmeong.member.domain.MemberPurgedEvent;

import lombok.RequiredArgsConstructor;

/**
 * [회원 파기 때 반려동물 삭제]
 * - 파기 트랜잭션 안에서 MemberPurgedEvent를 바로 받음
 * - 예외를 안 삼킴, 실패하면 회원 파기까지 롤백되고 다음 주기에 재시도
 * - AFTER_COMMIT이나 별도 트랜잭션이면 반려동물만 남으므로 안 씀
 */
@Component
@RequiredArgsConstructor
public class MemberPurgedEventListener {

    private final PetService petService;

    /**
     * 파기된 회원의 반려동물 삭제, 공동양육 연동 해제
     */
    @EventListener
    public void onMemberPurged(MemberPurgedEvent event) {
        petService.purgeMemberPets(event.mbrSn());
    }
}
