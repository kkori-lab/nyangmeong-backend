package com.nyangmeong.community.dto;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;

/**
 * [채팅 메시지 항목]
 * - 목록 조회와 실시간 전송 공용
 * - msgCn/shrnAddr는 DB 암호문을 서비스가 복호화, dtlAddr는 주소 문자열에서 나눔
 * - mine은 받는 사람마다 달라 전송할 때마다 만듦
 */
@Data
public class ChatMessageSummary {
    private Long chatMsgSn;
    private Integer msgSeq;
    private Long mbrSn;
    private Boolean mine;
    private String msgTypeCd;
    private String msgCn;
    private String shrnAddr;
    private String dtlAddr;
    private List<PostImageSummary> photos = List.of();
    private LocalDateTime regDt;

    /**
     * 받는 사람 기준 복사본
     */
    public ChatMessageSummary forViewer(Long viewerMbrSn) {
        ChatMessageSummary copy = new ChatMessageSummary();
        copy.setChatMsgSn(chatMsgSn);
        copy.setMsgSeq(msgSeq);
        copy.setMbrSn(mbrSn);
        copy.setMine(mbrSn != null && mbrSn.equals(viewerMbrSn));
        copy.setMsgTypeCd(msgTypeCd);
        copy.setMsgCn(msgCn);
        copy.setShrnAddr(shrnAddr);
        copy.setDtlAddr(dtlAddr);
        copy.setPhotos(photos);
        copy.setRegDt(regDt);
        return copy;
    }
}
