package com.nyangmeong.notification.domain;

import lombok.Data;

/**
 * [알림 수신자 VO]
 * - MBR의 메일 주소와 치환용 닉네임 컬럼만 담음
 */
@Data
public class NotificationRecipient {
    private Long mbrSn;
    private String acntEmlEnc;
    private String mbrNcnm;
}

