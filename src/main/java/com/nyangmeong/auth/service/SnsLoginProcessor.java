package com.nyangmeong.auth.service;

import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.nyangmeong.auth.dto.SnsLoginResponse;
import com.nyangmeong.auth.dto.SnsLoginResult;
import com.nyangmeong.global.error.CustomException;
import com.nyangmeong.global.error.ErrorCode;
import com.nyangmeong.global.external.SnsProfile;
import com.nyangmeong.global.external.SnsProvider;
import com.nyangmeong.global.log.AdminTaskLogService;
import com.nyangmeong.global.log.AdminTaskType;
import com.nyangmeong.global.security.crypto.FieldCryptoService;
import com.nyangmeong.global.security.domain.MemberAuthority;
import com.nyangmeong.global.security.domain.MemberStatus;
import com.nyangmeong.global.validation.PhoneNumberNormalizer;
import com.nyangmeong.member.domain.Member;
import com.nyangmeong.member.service.MemberService;
import com.nyangmeong.member.service.SnsSignupTokenManager;

import lombok.RequiredArgsConstructor;

/**
 * [SNS 로그인 처리]
 * - 제공자 계정에 연결된 회원이 있으면 로그인, 없으면 같은 이메일 회원 여부로 중복/복구/신규 가입 구분
 * - 같은 이메일의 정상 회원은 이메일 인증이 보장되는 제공자(카카오/구글)만 자동 연동 후 로그인, 그 밖(네이버, 정지 회원, 같은 제공자의 다른 계정 연결)은 중복 안내
 * - 이메일이 같다는 이유로 탈퇴 회원은 복구 안 함, 연결된 정지 회원은 MEMBER_INACTIVE, 탈퇴 보관 회원은 RECOVERY_AVAILABLE
 */
@Service
@RequiredArgsConstructor
public class SnsLoginProcessor {

    /** 같은 이메일의 회원에 자동 연동하는 제공자, 제공자가 인증한 이메일만 줌 */
    private static final Set<SnsProvider> AUTO_LINK_PROVIDERS = Set.of(SnsProvider.KAKAO, SnsProvider.GOOGLE);

    private final MemberService memberService;
    private final SnsSignupTokenManager snsSignupTokenManager;
    private final FieldCryptoService fieldCryptoService;
    private final AdminTaskLogService adminTaskLogService;

    /**
     * 로그인/가입 분기, 최종 로그인 기록과 관리자 로그인 기록을 한 트랜잭션으로 처리
     */
    @Transactional
    public SnsLoginResult process(SnsProfile profile) {
        SnsProvider provider = profile.provider();
        Member linked = memberService.findBySnsAccount(provider.getCode(), profile.accountId());
        if (linked != null) {
            return loginLinked(linked);
        }
        if (profile.email() == null || profile.email().isBlank()) {
            throw new CustomException(ErrorCode.SNS_EMAIL_NOT_PROVIDED);
        }
        Member sameEmail = memberService.findForLogin(fieldCryptoService.emailHmac(profile.email()));
        if (sameEmail != null) {
            if (canAutoLink(provider, sameEmail)) {
                memberService.linkSns(sameEmail.getMbrSn(), provider.getCode(), profile.accountId());
                return loginLinked(sameEmail);
            }
            SnsLoginResponse response = MemberStatus.WITHDRAWN.is(sameEmail.getMbrSttsCd())
                    ? SnsLoginResponse.recoveryAvailable(profile.email())
                    : SnsLoginResponse.emailDuplicate(profile.email());
            return SnsLoginResult.notLoggedIn(response);
        }
        String mblTelno = normalizeOrNull(profile.mblTelno());
        return SnsLoginResult.notLoggedIn(SnsLoginResponse.signupRequired(provider.getCode(), profile.email(), mblTelno,
                profile.ageCnfrmd(), snsSignupTokenManager.issue(profile, mblTelno)));
    }

    /** 자동 연동 대상, 인증 이메일 제공자와 정상 회원이고 같은 제공자 연동이 없을 때 */
    private boolean canAutoLink(SnsProvider provider, Member member) {
        if (!AUTO_LINK_PROVIDERS.contains(provider) || !MemberStatus.NORMAL.is(member.getMbrSttsCd())) {
            return false;
        }
        return memberService.getMember(member.getMbrSn()).snsAcntLinks().stream()
                .noneMatch(link -> provider.getCode().equals(link.snsOffrCd()));
    }

    /** 연결된 회원, 정상이면 로그인, 최종 로그인 갱신 전 값으로 닉네임 재안내 판단 */
    private SnsLoginResult loginLinked(Member member) {
        if (MemberStatus.WITHDRAWN.is(member.getMbrSttsCd())) {
            return SnsLoginResult.notLoggedIn(
                    SnsLoginResponse.recoveryAvailable(fieldCryptoService.decrypt(member.getAcntEmlEnc())));
        }
        if (!MemberStatus.NORMAL.is(member.getMbrSttsCd())) {
            throw new CustomException(ErrorCode.MEMBER_INACTIVE);
        }
        boolean ncnmReguide = "N".equals(member.getNcnmStngCmptnYn()) && member.getLastLgnDt() == null;
        memberService.recordLogin(member.getMbrSn());
        if (MemberAuthority.ADMIN.is(member.getMbrAuthrtCd())) {
            adminTaskLogService.record(member.getMbrSn(), AdminTaskType.LOGIN, "MBR", member.getMbrSn(), "관리자 로그인",
                    null, null);
        }
        return SnsLoginResult.login(member.getMbrSn(), SnsLoginResponse.login(ncnmReguide, member.getMbrNcnm()));
    }

    /** 제공자 번호 형식이 맞지 않으면 없는 것으로 보고 화면에서 직접 입력 */
    private String normalizeOrNull(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        try {
            return PhoneNumberNormalizer.normalize(raw);
        } catch (CustomException e) {
            return null;
        }
    }
}

