package net.jwsi.datahub.ingest.scheduler;

import java.util.List;
import java.util.Map;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.jwsi.datahub.common.code.Codes;
import net.jwsi.datahub.ingest.client.DatamartClient;
import net.jwsi.datahub.master.dto.ChargerInfoUpdate;
import net.jwsi.datahub.master.service.ChargerService;
import net.jwsi.datahub.master.service.DataLinkService;
import net.jwsi.datahub.master.vo.Charger;

@Slf4j
@Component
@RequiredArgsConstructor
public class ChargerInfoSync {
    private final DatamartClient datamart;
    private final ChargerService chargerService;
    private final DataLinkService dataLinkService;

    @Scheduled(fixedDelayString = "${datahub.datamart.charger-info-interval-ms:3600000}", initialDelay = 30000)
    public void scheduled() {
        if (datamart.chargerInfoSyncEnabled()) {
            sync();
        }
    }

    public void sync() {
        try {
            ChargerIndex index = new ChargerIndex(chargerService.all());
            if (index.statIds().isEmpty()) {
                return;
            }
            List<Map<String, Object>> rows = datamart.chargerInfos(index.statIds());
            int matched = 0;
            for (Map<String, Object> row : rows) {
                Charger c = index.find(row);
                if (c == null) {
                    continue;
                }
                matched++;
                chargerService.updateInfo(c.getChgrMngNo(), ChargerInfoUpdate.from(row));
            }
            dataLinkService.report(Codes.LINK_TYPE_CHARGER, "info", null);
            log.info("충전소 정보 연계: 조회 {}건, 매칭 {}건", rows.size(), matched);
        } catch (RuntimeException e) {
            log.warn("충전소 정보 연계 실패", e);
            dataLinkService.report(Codes.LINK_TYPE_CHARGER, "info",
                    "충전소 정보 연계 실패(" + e.getClass().getSimpleName() + ")");
        }
    }
}
