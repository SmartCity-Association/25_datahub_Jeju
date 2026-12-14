package net.jwsi.datahub.ingest.service;

import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.jwsi.datahub.common.code.SensorKind;
import net.jwsi.datahub.ingest.client.DatamartClient;
import net.jwsi.datahub.ingest.mapper.RawEventMapper;
import net.jwsi.datahub.ingest.vo.RawEvent;
import net.jwsi.datahub.ingest.vo.Snapshot;

@Slf4j
@Service
@RequiredArgsConstructor
public class SnapshotService {
    private final RawEventMapper rawEventMapper;
    private final DatamartClient datamart;

    public Snapshot find(SensorKind kind, long evtNo) {
        if (kind == SensorKind.CO2 || !datamart.snapshotEnabled()) {
            return null;
        }
        RawEvent key = rawEventMapper.selectSnapshotKey(kind.name(), evtNo);
        if (key == null || key.getDvcMngNo() == null || key.getOcrnDt() == null) {
            return null;
        }
        try {
            return Snapshot.fromBase64(datamart.snapshot(key.getDvcMngNo(), key.getOcrnDt()));
        } catch (DataAccessException e) {
            log.warn("스냅샷 조회 실패: 장치 {}, 발생 {} ({})", key.getDvcMngNo(), key.getOcrnDt(),
                    e.getMostSpecificCause().getClass().getSimpleName());
            return null;
        }
    }
}
