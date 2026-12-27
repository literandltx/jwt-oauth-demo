package com.literandltx.jwtoauthdemo.scheduler;

import com.literandltx.jwtoauthdemo.repository.RefreshTokenRepository;
import java.time.Duration;
import java.time.Instant;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Component
@RequiredArgsConstructor
public class RefreshTokenCleanupJob {

//    private static final Duration RETENTION = Duration.ofDays(7);
    private static final Duration RETENTION = Duration.ZERO;

    private final RefreshTokenRepository refreshTokenRepository;

//    @Scheduled(cron = "0 0 3 * * *", zone = "UTC")
    @Scheduled(cron = "0 * * * * *", zone = "UTC") // todo: test
    @Transactional
    public void deleteOldTokens() {
        Instant cutoff = Instant.now().minus(RETENTION);
        int deleted = refreshTokenRepository.deleteExpiredBefore(cutoff);
        log.info("Refresh token cleanup: deleted={}", deleted);
    }

}
