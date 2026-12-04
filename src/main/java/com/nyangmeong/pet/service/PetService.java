package com.nyangmeong.pet.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.nyangmeong.global.auth.BrupRole;
import com.nyangmeong.global.auth.PetAuthorizer;
import com.nyangmeong.global.code.CommonCodeService;
import com.nyangmeong.global.code.CommonCodeSummary;
import com.nyangmeong.global.error.CustomException;
import com.nyangmeong.global.error.ErrorCode;
import com.nyangmeong.global.notification.EventPublisher;
import com.nyangmeong.global.notification.NotificationEvent;
import com.nyangmeong.global.notification.NotificationType;
import com.nyangmeong.global.response.PageQuery;
import com.nyangmeong.global.response.PageResponse;
import com.nyangmeong.global.setting.SystemSettingService;
import com.nyangmeong.member.service.MemberService;
import com.nyangmeong.pet.domain.BrupLinkSttsHstry;
import com.nyangmeong.pet.domain.BrupRel;
import com.nyangmeong.pet.domain.LinkChangeType;
import com.nyangmeong.pet.domain.Pet;
import com.nyangmeong.pet.domain.PetCodeGroup;
import com.nyangmeong.pet.domain.PetCreatedEvent;
import com.nyangmeong.pet.domain.PetDeletedEvent;
import com.nyangmeong.pet.domain.PetColor;
import com.nyangmeong.pet.dto.AdminPetDistributionSummary;
import com.nyangmeong.pet.dto.AdminPetSummary;
import com.nyangmeong.pet.dto.CaregiverSummary;
import com.nyangmeong.pet.dto.PetCreateRequest;
import com.nyangmeong.pet.dto.PetLimitResponse;
import com.nyangmeong.pet.dto.PetResponse;
import com.nyangmeong.pet.dto.PetSummary;
import com.nyangmeong.pet.dto.PetUpdateRequest;
import com.nyangmeong.pet.mapper.CareMissionMapper;
import com.nyangmeong.pet.mapper.CaregiverInvitationMapper;
import com.nyangmeong.pet.mapper.PetMapper;
import com.nyangmeong.pet.mapper.PixelCharacterMapper;

import lombok.RequiredArgsConstructor;

/**
 * [반려동물 서비스]
 * - 삭제는 지출만 남김, 건강기록/AI 대화는 PetDeletedEvent 받는 쪽에서 삭제
 * - 목록 정렬 기준 미정, 지금은 양육관계 등록순
 */
@Service
@RequiredArgsConstructor
public class PetService {

    /** 관리자 대시보드 종/품종 분포 행 수 */
    private static final int DISTRIBUTION_LIMIT = 20;
    /** 품종을 직접 입력한 반려동물의 분포 품종 이름 */
    private static final String DRCT_INPT_VRTY_NM = "직접 입력";

    /** 케어미션 기준일 시간대 */
    private static final ZoneId MISSION_ZONE = ZoneId.of("Asia/Seoul");

    /** 삭제 해제 알림 이동 경로 */
    private static final String PET_LIST_PATH = "/mypage/pets";

    private final PetMapper petMapper;
    private final PetAuthorizer petAuthorizer;
    private final CommonCodeService commonCodeService;
    private final PixelCharacterMapper pixelCharacterMapper;
    private final EventPublisher eventPublisher;
    private final CareMissionMapper careMissionMapper;
    private final CaregiverInvitationMapper invitationMapper;
    private final ApplicationEventPublisher applicationEventPublisher;
    private final MemberService memberService;
    private final SystemSettingService systemSettingService;

    /**
     * 관리자 회원 상세 반려동물 목록 조회
     */
    @Transactional(readOnly = true)
    public PageResponse<AdminPetSummary> searchForAdmin(Long mbrSn, PageQuery pq) {
        memberService.checkExists(mbrSn);
        PageHelper.startPage(pq.pageOrDefault(), pq.sizeOrDefault());
        return PageResponse.of(new PageInfo<>(petMapper.selectAdminList(mbrSn, BrupRole.CO_PARENT.getCode())));
    }

    /**
     * 내 반려동물 목록 조회
     */
    @Transactional(readOnly = true)
    public List<PetSummary> searchMyPets(Long mbrSn) {
        return petMapper.selectList(mbrSn, BrupRole.CO_PARENT.getCode());
    }

    /**
     * 반려동물 상세 조회
     */
    @Transactional(readOnly = true)
    public PetResponse getPet(Long mbrSn, Long petSn) {
        petAuthorizer.checkCaregiver(mbrSn, petSn);
        return toResponse(mbrSn, loadPet(petSn));
    }

    /**
     * 내 반려동물 한도 조회, 최대 수/합계/남은 자리
     */
    @Transactional(readOnly = true)
    public PetLimitResponse getPetLimit(Long mbrSn) {
        int max = maxPetCount();
        int linked = petMapper.countLinkedPets(mbrSn);
        return new PetLimitResponse(max, linked, PetLimit.remaining(max, linked));
    }

    /**
     * 운영 설정의 계정당 반려동물 최대 수
     */
    private int maxPetCount() {
        return systemSettingService.get().getPetMaxCnt().intValue();
    }

    /**
     * 반려동물 등록
     */
    @Transactional
    public PetResponse createPet(Long mbrSn, PetCreateRequest req) {
        /** 동시 등록/수락 한도 초과 방지 */
        petMapper.lockMemberForPetLimit(mbrSn);
        int maxPetCount = maxPetCount();
        if (petMapper.countLinkedPets(mbrSn) >= maxPetCount) {
            throw PetLimit.exceeded(maxPetCount);
        }

        int primaryCount = petMapper.countPrimaryPets(mbrSn, BrupRole.PRIMARY.getCode());

        Pet pet = new Pet();
        pet.setPetNm(req.petNm());
        pet.setPetSeCd(req.petSeCd());
        pet.setVrtySn(req.vrtySn());
        pet.setVrtyDrctInptNm(emptyToNull(req.vrtyDrctInptNm()));
        pet.setPetBrdt(req.petBrdt());
        pet.setChipNo(emptyToNull(req.chipNo()));
        pet.setPetGndrCd(req.petGndrCd());
        pet.setNutrYn(Boolean.TRUE.equals(req.nutrYn()) ? "Y" : "N");
        pet.setPetBdwg(req.petBdwg());
        pet.setGoalBdwg(req.goalBdwg());
        /** 'N'이면 서버가 체중으로 계산하고 보낸 값은 무시 (FN-MYP-003-04) */
        pet.setBdwgRngDrctInptYn(req.bdwgRngDrctInptYn() == null ? "Y" : req.bdwgRngDrctInptYn());
        if ("N".equals(pet.getBdwgRngDrctInptYn())) {
            applyAutoBdwgRange(pet);
        } else {
            if (req.minBdwg() == null || req.maxBdwg() == null) {
                throw new CustomException(ErrorCode.INVALID_INPUT_VALUE, "minBdwg", "maxBdwg");
            }
            pet.setMinBdwg(req.minBdwg());
            pet.setMaxBdwg(req.maxBdwg());
        }
        pet.setColrCd(req.colrCd());
        pet.setColrDrctInptNm(emptyToNull(req.colrDrctInptNm()));
        pet.setChrcCn(emptyToNull(req.chrcCn()));
        pet.setAlgyCn(normalizeList(req.algyCn()));
        pet.setDssCn(normalizeList(req.dssCn()));
        checkPet(pet);

        String actorId = String.valueOf(mbrSn);
        pet.setRgtrId(actorId);
        pet.setMdfrId(actorId);
        petMapper.insertPet(pet);

        BrupRel rel = new BrupRel();
        rel.setPetSn(pet.getPetSn());
        rel.setMbrSn(mbrSn);
        rel.setBrupRoleCd(BrupRole.PRIMARY.getCode());
        /** 첫 반려동물이 대표 (FN-MYP-010-05) */
        rel.setRprsPetYn(primaryCount == 0 ? "Y" : "N");
        rel.setMdfrId(actorId);
        petMapper.insertBrupRel(rel);
        /** 미션 출제가 실패해도 등록은 성공 */
        applicationEventPublisher.publishEvent(new PetCreatedEvent(pet.getPetSn(), LocalDate.now(MISSION_ZONE)));

        return toResponse(mbrSn, loadPet(pet.getPetSn()));
    }

    /**
     * 반려동물 수정
     */
    @Transactional
    public PetResponse updatePet(Long mbrSn, Long petSn, PetUpdateRequest req) {
        petAuthorizer.checkCaregiver(mbrSn, petSn);
        boolean goalBdwgReset = Boolean.TRUE.equals(req.goalBdwgReset());
        if (goalBdwgReset && req.goalBdwg() != null) {
            throw new CustomException(ErrorCode.BAD_REQUEST);
        }
        Pet pet = loadPet(petSn);

        if (req.petNm() != null) {
            pet.setPetNm(req.petNm());
        }
        if (req.petSeCd() != null) {
            pet.setPetSeCd(req.petSeCd());
        }
        if (req.vrtySn() != null && hasText(req.vrtyDrctInptNm())) {
            throw new CustomException(ErrorCode.INVALID_INPUT_VALUE, "vrtySn", "vrtyDrctInptNm");
        }
        if (req.vrtySn() != null) {
            pet.setVrtySn(req.vrtySn());
            pet.setVrtyDrctInptNm(null);
        }
        if (req.vrtyDrctInptNm() != null) {
            pet.setVrtyDrctInptNm(emptyToNull(req.vrtyDrctInptNm()));
            if (pet.getVrtyDrctInptNm() != null) {
                pet.setVrtySn(null);
            }
        }
        if (req.petBrdt() != null) {
            pet.setPetBrdt(req.petBrdt());
        }
        if (req.chipNo() != null) {
            pet.setChipNo(emptyToNull(req.chipNo()));
        }
        if (req.petGndrCd() != null) {
            pet.setPetGndrCd(req.petGndrCd());
        }
        if (req.nutrYn() != null) {
            pet.setNutrYn(req.nutrYn() ? "Y" : "N");
        }
        if (req.petBdwg() != null) {
            pet.setPetBdwg(req.petBdwg());
        }
        if (req.goalBdwg() != null) {
            pet.setGoalBdwg(req.goalBdwg());
        }
        if (goalBdwgReset) {
            pet.setGoalBdwg(null);
        }
        /** 플래그 없이 범위만 오면 직접 입력('Y')으로 간주 (FN-MYP-003-04) */
        boolean rangeSent = req.minBdwg() != null || req.maxBdwg() != null;
        String nextYn = req.bdwgRngDrctInptYn() != null ? req.bdwgRngDrctInptYn()
                : (rangeSent ? "Y" : pet.getBdwgRngDrctInptYn());
        pet.setBdwgRngDrctInptYn(nextYn);
        if ("N".equals(nextYn)) {
            if (req.bdwgRngDrctInptYn() != null || req.petBdwg() != null) {
                applyAutoBdwgRange(pet);
            }
        } else {
            if (req.minBdwg() != null) {
                pet.setMinBdwg(req.minBdwg());
            }
            if (req.maxBdwg() != null) {
                pet.setMaxBdwg(req.maxBdwg());
            }
        }
        if (req.colrCd() != null) {
            pet.setColrCd(req.colrCd());
        }
        if (req.colrDrctInptNm() != null) {
            pet.setColrDrctInptNm(emptyToNull(req.colrDrctInptNm()));
        }
        if (req.chrcCn() != null) {
            pet.setChrcCn(emptyToNull(req.chrcCn()));
        }
        if (req.algyCn() != null) {
            pet.setAlgyCn(normalizeList(req.algyCn()));
        }
        if (req.dssCn() != null) {
            pet.setDssCn(normalizeList(req.dssCn()));
        }
        checkPet(pet);

        petMapper.updatePet(pet, String.valueOf(mbrSn));
        return toResponse(mbrSn, loadPet(petSn));
    }

    /**
     * 대표 반려동물 지정
     */
    @Transactional
    public void designateRepresentative(Long mbrSn, Long petSn) {
        /** 공동양육 동물은 대표 불가 (FN-MYP-010-05) */
        petAuthorizer.checkPrimary(mbrSn, petSn);
        String actorId = String.valueOf(mbrSn);
        petMapper.updateRepresentativeOff(mbrSn, actorId);
        petMapper.updateRepresentativeOn(mbrSn, petSn, actorId);
    }

    /**
     * 반려동물 삭제
     * - 이벤트 받는 쪽이 실패하면 전체 롤백
     * - 대표였으면 남은 첫 마리로 승계
     */
    @Transactional
    public void deletePet(Long mbrSn, Long petSn) {
        petAuthorizer.checkPrimary(mbrSn, petSn);
        deletePetCascade(mbrSn, petSn);
    }

    /**
     * 파기된 회원의 반려동물 삭제, 공동양육 연동 해제
     * - 한 건이라도 실패하면 전체 롤백, 다음 주기 재시도
     * - 공동양육 해제는 알림 안 보냄
     */
    @Transactional
    public void purgeMemberPets(Long mbrSn) {
        String actorId = String.valueOf(mbrSn);
        for (BrupRel rel : petMapper.selectLinkedRelsByMember(mbrSn)) {
            if (BrupRole.PRIMARY.is(rel.getBrupRoleCd())) {
                deletePetCascade(mbrSn, rel.getPetSn());
                continue;
            }
            if (petMapper.updateBrupRelUnlink(rel.getBrupRelSn(), actorId) == 0) {
                continue;
            }
            BrupLinkSttsHstry history = new BrupLinkSttsHstry();
            history.setBrupRelSn(rel.getBrupRelSn());
            history.setMbrSn(mbrSn);
            history.setLinkChgTypeCd(LinkChangeType.MEMBER_PURGED.getCode());
            petMapper.insertLinkHistory(history);
        }
    }

    /**
     * 반려동물 삭제 본문, deletePet과 purgeMemberPets 공용 (권한 검사 없음)
     */
    private void deletePetCascade(Long mbrSn, Long petSn) {
        Pet pet = loadPet(petSn);
        BrupRel own = petMapper.selectBrupRel(mbrSn, petSn);
        String actorId = String.valueOf(mbrSn);

        if (petMapper.updatePetDelete(petSn, actorId) == 0) {
            throw new CustomException(ErrorCode.PET_NOT_FOUND);
        }
        pixelCharacterMapper.updateHeldItemDeleteByPetSn(petSn);
        pixelCharacterMapper.updatePhotoDeleteByPetSn(petSn);
        pixelCharacterMapper.updateItemSheetDeleteByPetSn(petSn);
        pixelCharacterMapper.updateDeleteByPetSn(petSn, actorId);
        pixelCharacterMapper.updateJobDeleteByPetSn(petSn);
        careMissionMapper.updateDayMissionDeleteByPetSn(petSn);
        invitationMapper.updateTargetPetDeleteByPetSn(petSn);

        for (BrupRel coParent : petMapper.selectLinkedCoParentRels(petSn, BrupRole.CO_PARENT.getCode())) {
            if (petMapper.updateBrupRelUnlink(coParent.getBrupRelSn(), actorId) == 0) {
                continue;
            }
            BrupLinkSttsHstry history = new BrupLinkSttsHstry();
            history.setBrupRelSn(coParent.getBrupRelSn());
            history.setMbrSn(coParent.getMbrSn());
            history.setLinkChgTypeCd(LinkChangeType.PET_DELETED.getCode());
            petMapper.insertLinkHistory(history);
            eventPublisher.publish(new NotificationEvent(coParent.getMbrSn(), NotificationType.CO_PARENTING,
                    pet.getPetNm() + "의 기록이 정리되어 공동양육 연동이 해제되었어요", null, PET_LIST_PATH));
        }

        if (own != null && "Y".equals(own.getRprsPetYn())) {
            petMapper.updateRepresentativeOff(mbrSn, actorId);
            searchMyPets(mbrSn).stream()
                    .filter(summary -> BrupRole.PRIMARY.is(summary.getBrupRoleCd()))
                    .findFirst()
                    .ifPresent(next -> petMapper.updateRepresentativeOn(mbrSn, next.getPetSn(), actorId));
        }

        /** 같은 트랜잭션에서 받아야 해서 직접 발행 */
        applicationEventPublisher.publishEvent(new PetDeletedEvent(petSn));
    }

    /**
     * 양육자 목록 조회
     */
    @Transactional(readOnly = true)
    public List<CaregiverSummary> searchCaregivers(Long mbrSn, Long petSn) {
        petAuthorizer.checkCaregiver(mbrSn, petSn);
        BrupRel rel = petMapper.selectBrupRel(mbrSn, petSn);
        return visibleCaregivers(mbrSn, petSn, rel.getBrupRoleCd());
    }

    /**
     * 공동양육 연동 해제
     * - 주양육자는 강제 해제, 공동양육자는 본인만 자진 해제
     */
    @Transactional
    public void unlinkCaregiver(Long mbrSn, Long petSn, Long brupRelSn) {
        petAuthorizer.checkCaregiver(mbrSn, petSn);
        BrupRel target = petMapper.selectBrupRelBySn(brupRelSn);
        /** 주양육자 행은 해제 대상 아님 */
        if (target == null || !petSn.equals(target.getPetSn()) || !BrupRole.CO_PARENT.is(target.getBrupRoleCd())) {
            throw new CustomException(ErrorCode.CAREGIVER_NOT_FOUND);
        }

        LinkChangeType type;
        if (BrupRole.PRIMARY.is(petMapper.selectBrupRel(mbrSn, petSn).getBrupRoleCd())) {
            type = LinkChangeType.FORCED_UNLINKED;
        } else if (mbrSn.equals(target.getMbrSn())) {
            type = LinkChangeType.SELF_UNLINKED;
        } else {
            throw new CustomException(ErrorCode.PET_PRIMARY_ONLY);
        }

        if (petMapper.updateBrupRelUnlink(brupRelSn, String.valueOf(mbrSn)) == 0) {
            throw new CustomException(ErrorCode.CAREGIVER_NOT_FOUND);
        }
        BrupLinkSttsHstry history = new BrupLinkSttsHstry();
        history.setBrupRelSn(brupRelSn);
        history.setMbrSn(target.getMbrSn());
        history.setLinkChgTypeCd(type.getCode());
        petMapper.insertLinkHistory(history);

        /** 알림은 커밋 뒤 발송 */
        String actorNcnm = memberService.getMember(mbrSn).mbrNcnm();
        String petNm = loadPet(petSn).getPetNm();
        if (type == LinkChangeType.FORCED_UNLINKED) {
            eventPublisher.publish(new NotificationEvent(target.getMbrSn(), NotificationType.CO_PARENTING,
                    actorNcnm + "님이 " + petNm + "의 공동양육 연동을 해제했어요", null, PET_LIST_PATH));
        } else {
            eventPublisher.publish(new NotificationEvent(getPrimaryCaregiverMbrSn(petSn),
                    NotificationType.CO_PARENTING, actorNcnm + "님이 " + petNm + "의 공동양육을 그만뒀어요", null,
                    PET_LIST_PATH));
        }
    }

    /**
     * 연동 양육자 회원 번호
     * - 주양육자와 연동 중 공동양육자, 삭제된 반려동물은 빈 목록
     */
    @Transactional(readOnly = true)
    public List<Long> searchCaregiverMbrSns(Long petSn) {
        return petMapper.selectCaregiverMbrSns(petSn);
    }

    /**
     * 주양육자 회원 번호, 파일 폴더용 (권한 검사 없음)
     */
    @Transactional(readOnly = true)
    public Long getPrimaryCaregiverMbrSn(Long petSn) {
        Long mbrSn = petMapper.selectPrimaryCaregiverMbrSn(petSn, BrupRole.PRIMARY.getCode());
        if (mbrSn == null) {
            throw new CustomException(ErrorCode.PET_NOT_FOUND);
        }
        return mbrSn;
    }

    /**
     * 프로필 체중 동기화, PET_BDWG만 바꿈 (권한 검사 없음)
     * - 건강기록 쪽 트랜잭션 안에서 호출
     */
    @Transactional
    public void syncWeight(Long petSn, BigDecimal weight, Long actorMbrSn) {
        if (petMapper.updatePetWeight(petSn, weight, String.valueOf(actorMbrSn)) == 0) {
            throw new CustomException(ErrorCode.PET_NOT_FOUND);
        }
    }

    private Pet loadPet(Long petSn) {
        Pet pet = petMapper.selectPet(petSn);
        if (pet == null) {
            throw new CustomException(ErrorCode.PET_NOT_FOUND);
        }
        return pet;
    }

    private PetResponse toResponse(Long mbrSn, Pet pet) {
        BrupRel rel = petMapper.selectBrupRel(mbrSn, pet.getPetSn());
        List<CaregiverSummary> caregivers = visibleCaregivers(mbrSn, pet.getPetSn(), rel.getBrupRoleCd());
        String vrtyNm = pet.getVrtySn() != null ? petMapper.selectVrtyNm(pet.getVrtySn()) : null;
        return PetResponse.from(pet, vrtyNm, rel, caregivers);
    }

    /**
     * 역할별로 보이는 양육자 목록
     * - 공동양육자에게는 주양육자와 본인만 표시
     */
    private List<CaregiverSummary> visibleCaregivers(Long mbrSn, Long petSn, String myRoleCd) {
        List<CaregiverSummary> caregivers = petMapper.selectCaregivers(petSn, BrupRole.PRIMARY.getCode(),
                LinkChangeType.INVITATION_ACCEPTED.getCode());
        if (BrupRole.PRIMARY.is(myRoleCd)) {
            return caregivers;
        }
        return caregivers.stream()
                .filter(c -> BrupRole.PRIMARY.is(c.getBrupRoleCd()) || mbrSn.equals(c.getMbrSn()))
                .toList();
    }

    private void checkPet(Pet pet) {
        checkCode(PetCodeGroup.PET_SE, pet.getPetSeCd(), "petSeCd");
        checkCode(PetCodeGroup.GENDER, pet.getPetGndrCd(), "petGndrCd");
        checkCode(PetCodeGroup.COLOR, pet.getColrCd(), "colrCd");
        if (!PetColor.fits(pet.getPetSeCd(), pet.getColrCd())) {
            throw new CustomException(ErrorCode.INVALID_INPUT_VALUE, "colrCd");
        }

        if ((pet.getVrtySn() == null) == (pet.getVrtyDrctInptNm() == null)) {
            throw new CustomException(ErrorCode.INVALID_INPUT_VALUE, "vrtySn", "vrtyDrctInptNm");
        }
        if (pet.getVrtySn() != null && !petMapper.existsVrty(pet.getVrtySn(), pet.getPetSeCd())) {
            throw new CustomException(ErrorCode.BREED_NOT_FOUND);
        }

        if (PetColor.DIRECT_INPUT.is(pet.getColrCd())) {
            if (pet.getColrDrctInptNm() == null) {
                throw new CustomException(ErrorCode.INVALID_INPUT_VALUE, "colrDrctInptNm");
            }
        } else {
            pet.setColrDrctInptNm(null);
        }

        if (pet.getMinBdwg().compareTo(pet.getMaxBdwg()) >= 0) {
            throw new CustomException(ErrorCode.INVALID_INPUT_VALUE, "minBdwg", "maxBdwg");
        }
    }

    /**
     * 정상 범위를 현재 체중으로 계산해 채운다 (PetBdwgRange)
     */
    private void applyAutoBdwgRange(Pet pet) {
        PetBdwgRange range = PetBdwgRange.of(pet.getPetBdwg());
        pet.setMinBdwg(range.min());
        pet.setMaxBdwg(range.max());
    }

    private void checkCode(PetCodeGroup group, String code, String field) {
        boolean exists = commonCodeService.search(group.getCode()).stream()
                .map(CommonCodeSummary::getComCd)
                .anyMatch(c -> c.equals(code));
        if (!exists) {
            throw new CustomException(ErrorCode.INVALID_INPUT_VALUE, field);
        }
    }

    private String normalizeList(String value) {
        if (value == null) {
            return null;
        }
        String joined = Arrays.stream(value.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.joining(","));
        return joined.isEmpty() ? null : joined;
    }

    private String emptyToNull(String value) {
        return hasText(value) ? value : null;
    }

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }

    /**
     * 관리자 대시보드 종/품종 분포 (많은 순 상위 20)
     */
    @Transactional(readOnly = true)
    public List<AdminPetDistributionSummary> getDistribution() {
        return petMapper.selectDistribution(DRCT_INPT_VRTY_NM, DISTRIBUTION_LIMIT);
    }
}

