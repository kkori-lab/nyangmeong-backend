package com.nyangmeong.global.log;

import java.util.Map;

import org.springframework.boot.EnvironmentPostProcessor;
import org.springframework.boot.SpringApplication;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.MapPropertySource;
import org.springframework.core.env.Profiles;

import com.nyangmeong.global.file.FileRootResolver;

/**
 * [로그 폴더 결정]
 * - logback-spring.xml의 LOG_DIR은 app.log.dir을 읽음, logback이 뜨기 전에 값을 채워야 해서 EnvironmentPostProcessor로 둠
 * - app.log.dir이 비면 파일 저장 루트와 같은 규칙, prod이거나 그 밖의 OS는 지정 필수
 * - META-INF/spring.factories에 등록
 */
public class LogDirEnvironmentPostProcessor implements EnvironmentPostProcessor {

    static final String KEY = "app.log.dir";

    private static final String FOLDER = "logs";

    @Override
    public void postProcessEnvironment(ConfigurableEnvironment environment, SpringApplication application) {
        String configured = environment.getProperty(KEY);
        if (configured != null && !configured.isBlank()) {
            return;
        }
        boolean prod = environment.acceptsProfiles(Profiles.of("prod"));
        String dir = FileRootResolver.resolve(null, prod, System.getProperty("os.name"), System.getProperty("user.dir"), FOLDER, KEY)
                .toString();
        environment.getPropertySources().addLast(new MapPropertySource("logDirDefault", Map.of(KEY, dir)));
    }
}
