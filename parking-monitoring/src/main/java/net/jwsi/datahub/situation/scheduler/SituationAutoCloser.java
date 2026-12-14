package net.jwsi.datahub.situation.scheduler;

import java.time.LocalDateTime;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.jwsi.datahub.common.code.Codes;
import net.jwsi.datahub.common.lock.ZoneLocks;
import net.jwsi.datahub.config.DatahubProperties;
import net.jwsi.datahub.situation.mapper.SituationMapper;
import net.jwsi.datahub.situation.service.ResponseActionService;
import net.jwsi.datahub.situation.vo.Situation;

@Slf4j
@Component
@RequiredArgsConstructor
public class SituationAutoCloser {
    private final SituationMapper situationMapper;
    private final ResponseActionService responseActionService;
    private final DatahubProperties properties;
    private final ZoneLocks zoneLocks;
    private final TransactionTemplate tx;

    @Scheduled(fixedDelay = 60000, initialDelay = 60000)
    public void closeIdleSituations() {
        int idleMin = properties.getRisk().getAutoCloseMin();
        LocalDateTime before = LocalDateTime.now().minusMinutes(idleMin);
        for (Situation s : situationMapper.selectIdleSituations(before)) {
            zoneLocks.run(s.getZoneId(), () -> tx.execute(status -> {
                close(s, before, idleMin);
                return null;
            }));
        }
    }

    private void close(Situation s, LocalDateTime before, int idleMin) {
        LocalDateTime now = LocalDateTime.now();
        if (situationMapper.closeIdleSituation(s.getSttnId(), now, before) != 1) {
            return;
        }
        responseActionService.finish(s.getSttnId(), Codes.ACTN_EXPIRED, now, properties.getSystemUserId(),
                "마지막 감지 후 " + idleMin + "분간 추가 감지 없음");
        log.info("현장상황 자동 종료 #{} {} {}", s.getSttnId(), s.getSttnNm(), s.getNowRiskGrdNm());
    }
}
