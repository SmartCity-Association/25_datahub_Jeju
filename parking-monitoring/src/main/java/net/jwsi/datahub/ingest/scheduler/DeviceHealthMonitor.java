package net.jwsi.datahub.ingest.scheduler;

import java.time.LocalDateTime;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.jwsi.datahub.common.util.DateTimes;
import net.jwsi.datahub.config.DatahubProperties;
import net.jwsi.datahub.master.service.DeviceService;
import net.jwsi.datahub.master.vo.Device;
import net.jwsi.datahub.risk.RiskCodes;
import net.jwsi.datahub.situation.service.NormEventService;
import net.jwsi.datahub.situation.service.SituationService;
import net.jwsi.datahub.situation.vo.NormEvent;

@Slf4j
@Component
@RequiredArgsConstructor
public class DeviceHealthMonitor {
    private static final String NO_RESPONSE = "NO_RESPONSE";

    private final DeviceService deviceService;
    private final NormEventService normEventService;
    private final SituationService situationService;
    private final DatahubProperties properties;

    @Scheduled(fixedDelay = 60000, initialDelay = 45000)
    public void check() {
        DatahubProperties.Risk cfg = properties.getRisk();
        if (!cfg.isNoResponseEnabled()) {
            return;
        }
        LocalDateTime now = LocalDateTime.now();
        for (Device device : deviceService.silentSince(cfg.getNoResponseDeviceTypes(),
                now.minusMinutes(cfg.getNoResponseMin()))) {
            String dpcnId = RiskCodes.DEVICE + ":" + device.getDvcMngNo() + ":" + NO_RESPONSE + ":"
                    + device.getLastRcptnDt().format(DateTimes.COMPACT);
            if (normEventService.exists(dpcnId)) {
                continue;
            }
            try {
                situationService.accept(noResponseEvent(device, dpcnId, now));
            } catch (RuntimeException e) {
                log.warn("장비 무응답 처리 실패 {} ({})", device.getDvcMngNo(), e.getClass().getSimpleName());
                log.debug("장비 무응답 처리 실패 상세", e);
            }
        }
    }

    private static NormEvent noResponseEvent(Device device, String dpcnId, LocalDateTime now) {
        NormEvent e = NormEvent.of(RiskCodes.DEVICE, NO_RESPONSE, now);
        e.setSouEvtId(0L);
        e.setDvcMngNo(device.getDvcMngNo());
        e.setDvcNm(device.getDvcNm());
        e.locate(device.getPrkMngId(), device.getZoneId(), device.getZoneNm());
        e.setRcptnDt(now);
        e.setQltySttsCd(RiskCodes.GOOD);
        e.setDpcnId(dpcnId);
        e.setOrgnlEvtJson("{\"dvcMngNo\":\"" + device.getDvcMngNo() + "\",\"lastRcptnDt\":\""
                + device.getLastRcptnDt() + "\"}");
        return e;
    }
}
