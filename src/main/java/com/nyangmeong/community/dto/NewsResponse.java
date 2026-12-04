package com.nyangmeong.community.dto;

import java.time.LocalDateTime;

import lombok.Data;

/**
 * [뉴스 상세 응답]
 * - 외부 기사의 newsCn은 요약만, 전문은 orgtxtPath
 */
@Data
public class NewsResponse {
    private Long newsSn;
    private String newsClsfCd;
    private String newsSrcCd;
    private String newsSrcCdNm;
    private String srcPressNm;
    private String newsTtl;
    private String newsCn;
    private String orgtxtPath;
    private LocalDateTime pblcnDt;
    private String thmbUrlPath;
    private Long atchFileSn;
}
