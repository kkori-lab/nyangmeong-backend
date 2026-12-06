package com.nyangmeong.place.dto;

import java.math.BigDecimal;

import com.nyangmeong.global.aitool.AiCode;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * [장소 검색 조건]
 * - plcClsfCd 카테고리(PLCG01) 필수, keyword는 지역/상호명/키워드 100자 이하
 * - sw/ne는 검색 범위(지도 영역)의 남서/북동 모서리, cntr는 검색 실행 시점의 지도 중앙(거리 계산용)
 * - 좌표 6칸은 모두 보내거나 모두 생략(서비스 검사), 생략하면 전국 정확도순에 distance 없음, whole=true면 page를 무시하고 범위의 결과를 한 응답으로 반환
 */
@Data
public class PlaceSearchCond {
    @NotBlank
    @AiCode("PLCG01")
    private String plcClsfCd;
    @Size(max = 100)
    private String keyword;
    @DecimalMin("-90") @DecimalMax("90")
    private BigDecimal swLat;
    @DecimalMin("-180") @DecimalMax("180")
    private BigDecimal swLot;
    @DecimalMin("-90") @DecimalMax("90")
    private BigDecimal neLat;
    @DecimalMin("-180") @DecimalMax("180")
    private BigDecimal neLot;
    @DecimalMin("-90") @DecimalMax("90")
    private BigDecimal cntrLat;
    @DecimalMin("-180") @DecimalMax("180")
    private BigDecimal cntrLot;
    @Schema(description = "true면 쪽 없이 범위의 결과를 한 응답으로 준다(카카오 결과가 45건 이상이면 범위를 4등분해 모아 합친다). 생략하면 15건씩", example = "true")
    private Boolean whole;

    /**
     * 범위 한 번에 조회인지
     */
    public boolean isWholeArea() {
        return Boolean.TRUE.equals(whole);
    }

    /**
     * 좌표 6칸이 모두 있는지
     */
    public boolean hasCoordinates() {
        return swLat != null && swLot != null && neLat != null && neLot != null && cntrLat != null
                && cntrLot != null;
    }

    /**
     * 좌표 6칸이 모두 없는지
     */
    public boolean hasNoCoordinates() {
        return swLat == null && swLot == null && neLat == null && neLot == null && cntrLat == null
                && cntrLot == null;
    }
}

