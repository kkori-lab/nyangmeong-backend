package com.nyangmeong.community.dto;

import com.nyangmeong.global.aitool.AiCode;

import lombok.Data;

/**
 * [게시글 검색 조건]
 * - 게시판 필터와 키워드, 없으면 전체
 * - mineYn true면 내 글만 조회
 */
@Data
public class PostSearchCond {
    @AiCode("CMUG01")
    private String bbsCd;
    private String keyword;
    /** true면 로그인 회원의 글만 조회 */
    private boolean mineYn;
}

