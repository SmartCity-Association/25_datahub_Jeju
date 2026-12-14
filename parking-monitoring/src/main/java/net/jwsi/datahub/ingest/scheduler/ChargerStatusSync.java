package net.jwsi.datahub.ingest.scheduler;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.jwsi.datahub.common.code.Codes;
import net.jwsi.datahub.common.util.DateTimes;
import net.jwsi.datahub.common.util.Texts;
import net.jwsi.datahub.ingest.client.DatamartClient;
import net.jwsi.datahub.ingest.service.ChargerStatusService;
import net.jwsi.datahub.master.dto.ChargerStatusUpdate;
import net.jwsi.datahub.master.service.ChargerService;
import net.jwsi.datahub.master.service.DataLinkService;
import net.jwsi.datahub.master.vo.Charger;

@Slf4j
@Component
@RequiredArgsConstructor
public class ChargerStatusSync {
    private static final String SOURCE = "데이터마트 연계";

    private final DatamartClient datamart;
    private final ChargerService chargerService;
    private final ChargerStatusService chargerStatusService;
    private final DataLinkService dataLinkService;

    @Scheduled(fixedDelayString = "${datahub.datamart.charger-interval-ms:300000}", initialDelay = 20000)
    public void scheduled() {
        if (datamart.chargerSyncEnabled()) {
            sync();
        }
    }

    public void sync() {
        try {
            ChargerIndex index = new ChargerIndex(chargerService.all());
            if (index.statIds().isEmpty()) {
                return;
            }
            List<Map<String, Object>> rows = datamart.chargerStatuses(index.statIds());
            int matched = 0;
            int changed = 0;
            for (Map<String, Object> row : rows) {
                Charger c = index.find(row);
                String stts = Texts.trimToNull(row.get("CHGR_STTS_CD"));
                if (c == null || stts == null) {
                    continue;
                }
                matched++;
                if (chargerStatusService.apply(c, toUpdate(c, stts, row), SOURCE)) {
                    changed++;
                }
                LocalDateTime syncDt = DateTimes.toLocal(row.get("SYNC_DT"));
                chargerService.markSynced(c.getChgrMngNo(), syncDt == null ? LocalDateTime.now() : syncDt);
            }
            dataLinkService.report(Codes.LINK_TYPE_CHARGER, "status", null);
            log.info("충전기 상태 연계: 조회 {}건, 매칭 {}건, 변경 {}건", rows.size(), matched, changed);
        } catch (RuntimeException e) {
            log.warn("충전기 상태 연계 실패", e);
            dataLinkService.report(Codes.LINK_TYPE_CHARGER, "status",
                    "충전기 상태 연계 실패(" + e.getClass().getSimpleName() + ")");
        }
    }

    private static ChargerStatusUpdate toUpdate(Charger c, String stts, Map<String, Object> row) {
        LocalDateTime updated = DateTimes.toLocal(row.get("STTS_UPD_DT"));
        return new ChargerStatusUpdate(stts, updated == null ? c.getSttsUpdDt() : updated,
                DateTimes.toLocal(row.get("LAST_CHRG_BGNG_DT")), DateTimes.toLocal(row.get("LAST_CHRG_END_DT")),
                DateTimes.toLocal(row.get("NOW_CHRG_BGNG_DT")));
    }
}
