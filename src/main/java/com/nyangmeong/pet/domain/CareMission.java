package com.nyangmeong.pet.domain;

import java.util.Arrays;
import java.util.Optional;

/**
 * [케어미션]
 * - CARE_MSN 행을 MSN_NM으로 찾음, 이름을 바꾸면 insert_base_data도 같이 바꿈
 * - 케어리스트 미션은 건강기록 기본 항목만, 사용자 추가/처방약/반복 예방은 제외
 * - 등급/배점은 DB가 아니라 여기에 둠 (※신규 정책), CARE_MSN.CMPN_PNT는 배점에 안 씀
 */
public enum CareMission {
    TOILET_CLEANING("화장실 청소하기", CareMissionPool.DAILY, Condition.ALWAYS, Grade.EASY, true),
    TOOTH_BRUSHING("양치하기", CareMissionPool.DAILY, Condition.ALWAYS, Grade.HARD, true),
    BRUSHING("빗질하기", CareMissionPool.DAILY, Condition.ALWAYS, Grade.NORMAL, true),
    PAW_CARE("발 상태 확인하기", CareMissionPool.DAILY, Condition.ALWAYS, Grade.EASY, true),
    PLAY("놀이하기", CareMissionPool.DAILY, Condition.ALWAYS, Grade.NORMAL, true),
    WEIGHT_RECORD("체중 기록하기", CareMissionPool.DAILY, Condition.ALWAYS, Grade.EASY, false),
    MEAL_RECORD("식사량 기록하기", CareMissionPool.DAILY, Condition.ALWAYS, Grade.NORMAL, false),
    WATER_RECORD("음수량 기록하기", CareMissionPool.DAILY, Condition.ALWAYS, Grade.EASY, false),
    STOOL_RECORD("배변 기록하기", CareMissionPool.DAILY, Condition.ALWAYS, Grade.EASY, false),
    EXPENSE_CREATE("가계부 지출 등록하기", CareMissionPool.ACTIVITY, Condition.ALWAYS, Grade.EASY, false),
    SCHEDULE_CREATE("케어 캘린더 일정 등록하기", CareMissionPool.ACTIVITY, Condition.ALWAYS, Grade.EASY, false),
    EAR_CLEANING("귀 청소하기", CareMissionPool.ACTIVITY, Condition.ALWAYS, Grade.NORMAL, true),
    NAIL_CARE("발톱 관리하기", CareMissionPool.ACTIVITY, Condition.ALWAYS, Grade.HARD, true),
    BATH("목욕하기", CareMissionPool.ACTIVITY, Condition.ALWAYS, Grade.HARD, true),
    EYE_CARE("눈곱 닦기", CareMissionPool.ACTIVITY, Condition.ALWAYS, Grade.EASY, true),
    PAW_HAIR_CARE("발바닥 털 다듬기", CareMissionPool.ACTIVITY, Condition.ALWAYS, Grade.HARD, true),
    MOUTH_CHECK("잇몸·치석 확인하기", CareMissionPool.ACTIVITY, Condition.ALWAYS, Grade.EASY, true),
    WALK_RECORD("산책 기록하기", CareMissionPool.ACTIVITY, Condition.DOG, Grade.HARD, false),
    OBSERVATION_RECORD("관찰 기록 추가하기", CareMissionPool.ACTIVITY, Condition.OBSERVING, Grade.NORMAL, false),
    PET_STORY_POST("펫이야기 글 등록하기", CareMissionPool.ACTIVITY, Condition.REPRESENTATIVE, Grade.HARD, false),
    PET_STORY_COMMENT("펫이야기 댓글 작성하기", CareMissionPool.ACTIVITY, Condition.REPRESENTATIVE, Grade.EASY, false);

    /** 반려동물당 하루 총 배점 */
    public static final int DAILY_TOTAL_PNT = 60;

    /** 반려동물당 하루 출제 수 */
    public static final int ISSUE_COUNT = 8;

    /**
     * [출제 조건]
     */
    public enum Condition {
        ALWAYS, DOG, OBSERVING, REPRESENTATIVE
    }

    /**
     * [등급] 고정 배점, 조합을 못 만드는 날 비율 배분용 가중치
     */
    public enum Grade {
        EASY(5, 1), NORMAL(10, 2), HARD(15, 3);

        private final int point;
        private final int weight;

        Grade(int point, int weight) {
            this.point = point;
            this.weight = weight;
        }

        public int getPoint() {
            return point;
        }

        public int getWeight() {
            return weight;
        }
    }

    private final String msnNm;
    private final CareMissionPool pool;
    private final Condition condition;
    private final Grade grade;
    private final boolean careList;

    CareMission(String msnNm, CareMissionPool pool, Condition condition, Grade grade, boolean careList) {
        this.msnNm = msnNm;
        this.pool = pool;
        this.condition = condition;
        this.grade = grade;
        this.careList = careList;
    }

    public String getMsnNm() {
        return msnNm;
    }

    public CareMissionPool getPool() {
        return pool;
    }

    public Grade getGrade() {
        return grade;
    }

    /**
     * 케어리스트 기본 항목 미션 여부
     */
    public boolean isCareList() {
        return careList;
    }

    /**
     * 미션명으로 케어미션 조회
     */
    public static Optional<CareMission> fromMsnNm(String msnNm) {
        return Arrays.stream(values()).filter(m -> m.msnNm.equals(msnNm)).findFirst();
    }

    /**
     * 출제 조건 충족 여부
     */
    public boolean canIssue(boolean dog, boolean observing, boolean representative) {
        return switch (condition) {
            case ALWAYS -> true;
            case DOG -> dog;
            case OBSERVING -> observing;
            case REPRESENTATIVE -> representative;
        };
    }
}
