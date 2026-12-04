package com.nyangmeong.member.dto;

import com.nyangmeong.member.domain.Terms;

/**
 * [약관 전문 응답]
 * - 전문은 길어도 자르지 않음
 */
public record TermsResponse(Long trmsSn, String trmsFixIdntfKey, String trmsVerId, String trmsTtl, String trmsCn,
        boolean esntlAgreYn) {

    public static TermsResponse from(Terms terms) {
        return new TermsResponse(terms.getTrmsSn(), terms.getTrmsFixIdntfKey(), terms.getTrmsVerId(),
                terms.getTrmsTtl(), terms.getTrmsCn(), "Y".equals(terms.getEsntlAgreYn()));
    }
}
