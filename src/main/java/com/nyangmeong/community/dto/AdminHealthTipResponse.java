package com.nyangmeong.community.dto;

/**
 * [관리자 오늘의 건강팁 현황 항목]
 * - 자동 선정은 hlthInfoExpsrSeq null
 */
public record AdminHealthTipResponse(Long pstSn, String pstTtl, Integer hlthInfoExpsrSeq) {

    public static AdminHealthTipResponse from(HealthTipSlot slot) {
        return new AdminHealthTipResponse(slot.post().getPstSn(), slot.post().getPstTtl(), slot.hlthInfoExpsrSeq());
    }
}
