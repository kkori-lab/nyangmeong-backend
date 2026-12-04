package com.nyangmeong.member.dto;

import java.util.List;

/**
 * [비밀번호 찾기 계정 판단 결과]
 * - certRslt는 PASSWORD_RESET_READY / SNS_ONLY / MEMBER_NOT_FOUND / MEMBER_WITHDRAWN
 * - snsOffrCds는 SNS_ONLY일 때만 연결된 제공자 코드, mbrSn은 PASSWORD_RESET_READY일 때만, 그 밖에는 null
 */
public record PasswordResetAccount(String certRslt, List<String> snsOffrCds, Long mbrSn) {

    public PasswordResetAccount(String certRslt, List<String> snsOffrCds) {
        this(certRslt, snsOffrCds, null);
    }

    public boolean resettable() {
        return EmailCertificationResponse.PASSWORD_RESET_READY.equals(certRslt);
    }
}
