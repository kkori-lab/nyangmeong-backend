package com.nyangmeong.pet.service;

import com.nyangmeong.global.error.CustomException;
import com.nyangmeong.global.error.ErrorCode;

/**
 * [계정당 반려동물 한도]
 * - 주양육과 공동양육을 합친 최대 수는 운영 설정(PET_MAX_CNT)
 */
final class PetLimit {

    private PetLimit() {
    }

    /**
     * 더 함께할 수 있는 수 (이미 넘었으면 0)
     */
    static int remaining(int max, int currentCount) {
        return Math.max(0, max - currentCount);
    }

    /**
     * 한도 초과 문구, 운영 설정의 최대 수 포함
     */
    static String message(int max) {
        return ErrorCode.PET_LIMIT_EXCEEDED.message().formatted(max);
    }

    /**
     * 한도 초과 예외
     */
    static CustomException exceeded(int max) {
        return CustomException.withMessage(ErrorCode.PET_LIMIT_EXCEEDED, message(max));
    }
}
