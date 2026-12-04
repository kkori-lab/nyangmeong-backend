package com.nyangmeong.health.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.nyangmeong.global.auth.PetAuthorizer;
import com.nyangmeong.global.error.CustomException;
import com.nyangmeong.global.error.ErrorCode;
import com.nyangmeong.health.domain.DailyHealthRecord;
import com.nyangmeong.health.domain.DailyRecordIndicator;
import com.nyangmeong.health.domain.HealthCodeGroup;
import com.nyangmeong.health.dto.DailyHealthRecordCreateRequest;
import com.nyangmeong.health.dto.DailyHealthRecordResponse;
import com.nyangmeong.health.dto.DailyHealthRecordSearchCond;
import com.nyangmeong.health.dto.DailyHealthRecordSummary;
import com.nyangmeong.health.dto.DailyHealthRecordUpdateRequest;
import com.nyangmeong.health.mapper.DailyHealthRecordMapper;
import com.nyangmeong.pet.domain.CareMission;
import com.nyangmeong.pet.service.CareMissionService;
import com.nyangmeong.pet.service.PetService;

import lombok.RequiredArgsConstructor;

/**
 * [일상 건강기록 서비스]
 * - 날짜별 합계는 안 묶고 프론트가 묶음
 */
@Service
@RequiredArgsConstructor
public class DailyHealthRecordService {

    /** 체중 기록 상한(kg) */
    private static final BigDecimal MAX_WEIGHT_KG = new BigDecimal("200");

    /** 산책 기록 1회 상한(분) */
    private static final BigDecimal MAX_WALK_MIN = new BigDecimal("120");

    /** 음수량 1회 상한 배율(체중 1kg당 ml) */
    private static final BigDecimal MAX_WATER_ML_PER_KG = new BigDecimal("100");

    /** 식사량 1회 상한 배율(체중 1kg당 g) */
    private static final BigDecimal MAX_MEAL_G_PER_KG = new BigDecimal("50");

    /** 기록 시각 허용 여유(분), PC와 서버 시계 차이 */
    private static final long RCD_DT_CLOCK_SKEW_MIN = 5;

    private static final ZoneId ZONE = ZoneId.of("Asia/Seoul");

    /** 일괄 등록 최대 건수 */
    private static final int MAX_BULK_SIZE = 5;

    private static final Map<DailyRecordIndicator, CareMission> MISSIONS = new EnumMap<>(DailyRecordIndicator.class);

    static {
        MISSIONS.put(DailyRecordIndicator.WEIGHT, CareMission.WEIGHT_RECORD);
        MISSIONS.put(DailyRecordIndicator.MEAL, CareMission.MEAL_RECORD);
        MISSIONS.put(DailyRecordIndicator.WATER, CareMission.WATER_RECORD);
        MISSIONS.put(DailyRecordIndicator.STOOL, CareMission.STOOL_RECORD);
        MISSIONS.put(DailyRecordIndicator.WALK, CareMission.WALK_RECORD);
    }

    private final DailyHealthRecordMapper dailyHealthRecordMapper;
    private final PetAuthorizer petAuthorizer;
    private final CareMissionService careMissionService;
    private final PetService petService;

    /**
     * 일상 건강기록 목록 조회
     */
    @Transactional(readOnly = true)
    public List<DailyHealthRecordSummary> search(Long mbrSn, Long petSn, DailyHealthRecordSearchCond cond) {
        petAuthorizer.checkCaregiver(mbrSn, petSn);
        if (cond.getDailyRcdIdctCd() != null && DailyRecordIndicator.of(cond.getDailyRcdIdctCd()).isEmpty()) {
            throw invalid();
        }
        if (cond.getFromYmd() != null && cond.getToYmd() != null && cond.getFromYmd().isAfter(cond.getToYmd())) {
            throw invalid();
        }
        cond.setPetSn(petSn);
        return dailyHealthRecordMapper.selectList(cond);
    }

    /**
     * 일상 건강기록 등록
     */
    @Transactional
    public DailyHealthRecordResponse create(Long mbrSn, Long petSn, DailyHealthRecordCreateRequest req) {
        petAuthorizer.checkCaregiver(mbrSn, petSn);
        DailyRecordIndicator indicator = checkCreate(mbrSn, petSn, req);
        return insert(mbrSn, petSn, indicator, req);
    }

    /**
     * 일상 건강기록 일괄 등록
     * - 하나라도 틀리면 전부 저장 안 함, 음수량/식사량 상한은 요청 전 프로필 체중으로 계산
     */
    @Transactional
    public List<DailyHealthRecordResponse> createAll(Long mbrSn, Long petSn,
            List<DailyHealthRecordCreateRequest> values) {
        petAuthorizer.checkCaregiver(mbrSn, petSn);
        if (values == null || values.isEmpty() || values.size() > MAX_BULK_SIZE) {
            throw invalid();
        }
        Set<String> codes = new HashSet<>();
        for (DailyHealthRecordCreateRequest req : values) {
            if (!codes.add(req.dailyRcdIdctCd())) {
                throw invalid();
            }
        }

        List<DailyRecordIndicator> indicators = new ArrayList<>();
        for (int i = 0; i < values.size(); i++) {
            try {
                indicators.add(checkCreate(mbrSn, petSn, values.get(i)));
            } catch (CustomException e) {
                throw withIndex(e, i);
            }
        }

        List<DailyHealthRecordResponse> responses = new ArrayList<>();
        for (int i = 0; i < values.size(); i++) {
            responses.add(insert(mbrSn, petSn, indicators.get(i), values.get(i)));
        }
        return responses;
    }

    private DailyRecordIndicator checkCreate(Long mbrSn, Long petSn, DailyHealthRecordCreateRequest req) {
        DailyRecordIndicator indicator = DailyRecordIndicator.of(req.dailyRcdIdctCd())
                .orElseThrow(() -> invalid("dailyRcdIdctCd"));
        checkValue(mbrSn, petSn, indicator, req.rcdNvl(), req.crsdSttsCd());
        checkRecordTime(req.rcdDt());
        return indicator;
    }

    /**
     * 저장 뒤 케어미션 반영, 체중 동기화
     */
    private DailyHealthRecordResponse insert(Long mbrSn, Long petSn, DailyRecordIndicator indicator,
            DailyHealthRecordCreateRequest req) {
        String actorId = String.valueOf(mbrSn);
        DailyHealthRecord record = new DailyHealthRecord();
        record.setPetSn(petSn);
        record.setDailyRcdIdctCd(indicator.getCode());
        record.setRcdNvl(req.rcdNvl());
        record.setCrsdSttsCd(req.crsdSttsCd());
        record.setRcdDt(req.rcdDt());
        record.setRgtrId(actorId);
        record.setMdfrId(actorId);
        dailyHealthRecordMapper.insertRecord(record);

        careMissionService.reflect(petSn, MISSIONS.get(indicator), mbrSn);
        syncWeight(indicator, petSn, mbrSn);
        return DailyHealthRecordResponse.from(dailyHealthRecordMapper.selectSummary(record.getDailyHlthRcdSn()));
    }

    /**
     * 오류 칸 이름 앞에 values[번호]. 붙임
     */
    private CustomException withIndex(CustomException e, int index) {
        if (e.getFields().isEmpty()) {
            return e;
        }
        String[] fields = e.getFields().stream()
                .map(field -> "values[" + index + "]." + field)
                .toArray(String[]::new);
        return new CustomException(e.getErrorCode(), fields);
    }

    /**
     * 일상 건강기록 수정
     * - 보낸 값만 수정
     */
    @Transactional
    public DailyHealthRecordResponse update(Long mbrSn, Long petSn, Long dailyHlthRcdSn,
            DailyHealthRecordUpdateRequest req) {
        petAuthorizer.checkCaregiver(mbrSn, petSn);
        DailyHealthRecord record = getOwn(petSn, dailyHlthRcdSn);
        DailyRecordIndicator indicator = DailyRecordIndicator.of(record.getDailyRcdIdctCd())
                .orElseThrow(this::invalid);

        if (indicator.isStool()) {
            if (req.rcdNvl() != null) {
                throw invalid("rcdNvl");
            }
            if (req.crsdSttsCd() != null) {
                checkStoolStatus(req.crsdSttsCd());
                record.setCrsdSttsCd(req.crsdSttsCd());
            }
        } else {
            if (req.crsdSttsCd() != null) {
                throw invalid("crsdSttsCd");
            }
            if (req.rcdNvl() != null) {
                checkNumber(mbrSn, petSn, indicator, req.rcdNvl());
                record.setRcdNvl(req.rcdNvl());
            }
        }
        if (req.rcdDt() != null) {
            checkRecordTime(req.rcdDt());
            record.setRcdDt(req.rcdDt());
        }
        dailyHealthRecordMapper.updateRecord(record, String.valueOf(mbrSn));
        syncWeight(indicator, petSn, mbrSn);
        return DailyHealthRecordResponse.from(dailyHealthRecordMapper.selectSummary(dailyHlthRcdSn));
    }

    /**
     * 일상 건강기록 삭제
     */
    @Transactional
    public void delete(Long mbrSn, Long petSn, Long dailyHlthRcdSn) {
        petAuthorizer.checkCaregiver(mbrSn, petSn);
        DailyHealthRecord record = getOwn(petSn, dailyHlthRcdSn);
        dailyHealthRecordMapper.deleteRecord(dailyHlthRcdSn, String.valueOf(mbrSn));
        DailyRecordIndicator.of(record.getDailyRcdIdctCd()).ifPresent(indicator -> syncWeight(indicator, petSn, mbrSn));
    }

    private DailyHealthRecord getOwn(Long petSn, Long dailyHlthRcdSn) {
        DailyHealthRecord record = dailyHealthRecordMapper.selectRecord(petSn, dailyHlthRcdSn);
        if (record == null) {
            throw new CustomException(ErrorCode.DAILY_HEALTH_RECORD_NOT_FOUND);
        }
        return record;
    }

    /**
     * 배변상태는 상태 코드만, 나머지는 수치만 허용
     */
    private void checkValue(Long mbrSn, Long petSn, DailyRecordIndicator indicator, BigDecimal rcdNvl,
            String crsdSttsCd) {
        if (indicator.isStool()) {
            if (rcdNvl != null) {
                throw invalid("rcdNvl");
            }
            if (crsdSttsCd == null) {
                throw invalid("crsdSttsCd");
            }
            checkStoolStatus(crsdSttsCd);
            return;
        }
        if (crsdSttsCd != null) {
            throw invalid("crsdSttsCd");
        }
        if (rcdNvl == null) {
            throw invalid("rcdNvl");
        }
        checkNumber(mbrSn, petSn, indicator, rcdNvl);
    }

    private void checkStoolStatus(String crsdSttsCd) {
        if (!dailyHealthRecordMapper.existsChildCode(HealthCodeGroup.STOOL_STATUS.getCode(), crsdSttsCd)) {
            throw invalid("crsdSttsCd");
        }
    }

    /**
     * 음수량/식사량 상한은 프로필 체중에 비례
     */
    private void checkNumber(Long mbrSn, Long petSn, DailyRecordIndicator indicator, BigDecimal rcdNvl) {
        if (rcdNvl.signum() <= 0) {
            throw invalid("rcdNvl");
        }
        if (indicator == DailyRecordIndicator.WEIGHT && rcdNvl.compareTo(MAX_WEIGHT_KG) > 0) {
            throw invalid("rcdNvl");
        }
        if (indicator == DailyRecordIndicator.WALK && rcdNvl.compareTo(MAX_WALK_MIN) > 0) {
            throw invalid("rcdNvl");
        }
        BigDecimal perKg = switch (indicator) {
            case WATER -> MAX_WATER_ML_PER_KG;
            case MEAL -> MAX_MEAL_G_PER_KG;
            default -> null;
        };
        if (perKg != null && rcdNvl.compareTo(petService.getPet(mbrSn, petSn).petBdwg().multiply(perKg)) > 0) {
            throw invalid("rcdNvl");
        }
    }

    /**
     * 남은 최신 체중으로 프로필 동기화, 남은 기록이 없으면 그대로
     */
    private void syncWeight(DailyRecordIndicator indicator, Long petSn, Long mbrSn) {
        if (indicator != DailyRecordIndicator.WEIGHT) {
            return;
        }
        BigDecimal latest = dailyHealthRecordMapper.selectLatestWeight(petSn, DailyRecordIndicator.WEIGHT.getCode());
        if (latest != null) {
            petService.syncWeight(petSn, latest, mbrSn);
        }
    }

    /**
     * 기록 시각은 지금까지만 허용, 예정은 캘린더에서 등록
     */
    private void checkRecordTime(LocalDateTime rcdDt) {
        if (rcdDt != null && rcdDt.isAfter(LocalDateTime.now(ZONE).plusMinutes(RCD_DT_CLOCK_SKEW_MIN))) {
            throw invalid("rcdDt");
        }
    }

    private CustomException invalid(String... fields) {
        return new CustomException(ErrorCode.INVALID_INPUT_VALUE, fields);
    }
}

