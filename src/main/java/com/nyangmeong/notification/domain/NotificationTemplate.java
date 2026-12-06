package com.nyangmeong.notification.domain;

import lombok.Data;

/**
 * [알림 템플릿 VO]
 * - NOTI_TMPLT 1:1, 알림 유형과 채널당 1행
 */
@Data
public class NotificationTemplate {
    private Long notiTmpltSn;
    private String notiTypeCd;
    private String notiChnlCd;
    private String notiTtl;
    private String notiCn;
    private String useYn;
    private String rgtrId;
    private String mdfrId;
}
