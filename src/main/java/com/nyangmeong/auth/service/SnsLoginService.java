package com.nyangmeong.auth.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.nyangmeong.auth.dto.SnsLoginRequest;
import com.nyangmeong.auth.dto.SnsLoginResult;
import com.nyangmeong.global.error.CustomException;
import com.nyangmeong.global.error.ErrorCode;
import com.nyangmeong.global.external.SnsOAuthClient;
import com.nyangmeong.global.external.SnsProfile;
import com.nyangmeong.global.external.SnsProvider;

import lombok.RequiredArgsConstructor;

/**
 * [SNS 로그인 서비스]
 * - 제공자 호출(최대 두 번, 각 제한 시간까지)은 DB 연결을 안 잡게 트랜잭션 밖에서, 로그인/가입 분기는 SnsLoginProcessor 트랜잭션에서 실행
 */
@Service
@RequiredArgsConstructor
public class SnsLoginService {

    private final SnsOAuthClient snsOAuthClient;
    private final SnsLoginProcessor snsLoginProcessor;

    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public SnsLoginResult login(SnsLoginRequest req) {
        return login(req, null);
    }

    /**
     * requestOrigin은 브라우저 요청의 Origin 헤더, 토큰 교환의 redirect_uri를 프론트가 쓴 주소에 맞춤
     */
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public SnsLoginResult login(SnsLoginRequest req, String requestOrigin) {
        SnsProvider provider = SnsProvider.fromCode(req.snsOffrCd());
        if (provider == null) {
            throw new CustomException(ErrorCode.BAD_REQUEST);
        }
        SnsProfile profile = snsOAuthClient.fetchProfile(provider, req.code(), req.state(), requestOrigin);
        return snsLoginProcessor.process(profile);
    }
}

