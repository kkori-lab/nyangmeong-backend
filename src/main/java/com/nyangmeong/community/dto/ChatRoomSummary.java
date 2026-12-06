package com.nyangmeong.community.dto;

import java.time.LocalDateTime;

import lombok.Data;

/**
 * [채팅 목록 항목]
 * - ctptMbr*는 상대 회원
 * - lastMsgCn은 서비스가 복호화하거나 사진/주소 안내 문구로 바꿈, 내가 나가기 전 메시지는 안 씀
 * - ctptLeft는 상대가 나갔으면 true
 */
@Data
public class ChatRoomSummary {
    private Long otoChatRoomSn;
    private String chatRoomSttsCd;
    private Long pstSn;
    private String pstTtl;
    private Long ctptMbrSn;
    private String ctptMbrNcnm;
    private Long ctptProfileAtchFileSn;
    private String myRole;
    private String mtchDlngSttsCd;
    private String lastMsgTypeCd;
    private String lastMsgCn;
    private LocalDateTime lastMsgDt;
    private Integer unreadCnt;
    private boolean ctptLeft;
}
