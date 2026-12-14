package net.jwsi.datahub.incident.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import net.jwsi.datahub.common.code.Codes;
import net.jwsi.datahub.incident.mapper.IncidentMapper;
import net.jwsi.datahub.incident.mapper.IncidentStatsMapper;
import net.jwsi.datahub.master.service.ChargerService;

@Service
@RequiredArgsConstructor
public class StatsService {
    private static final int DASHBOARD_PENDING_LIMIT = 30;
    private static final LocalDateTime ALL_TIME = LocalDate.of(2000, 1, 1).atStartOfDay();

    private final IncidentStatsMapper statsMapper;
    private final IncidentMapper incidentMapper;
    private final ChargerService chargerService;

    public Map<String, Object> statistics(LocalDate fromYmd, LocalDate toYmd, String prkMngId) {
        LocalDateTime from = fromYmd.atStartOfDay();
        LocalDateTime to = toYmd.plusDays(1).atStartOfDay();
        Map<String, Object> summary = new LinkedHashMap<>(statsMapper.statsProcessingTime(from, to, prkMngId));
        double total = number(summary.get("totalCnt"));
        double done = number(summary.get("doneCnt"));
        double falseCnt = number(summary.get("falseCnt"));
        summary.put("completionRate", total - falseCnt > 0 ? round1(done * 100 / (total - falseCnt)) : null);
        summary.put("falseAlarmRate", total > 0 ? round1(falseCnt * 100 / total) : null);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("fromYmd", fromYmd);
        result.put("toYmd", toYmd);
        result.put("criteria", "최종이벤트 발생일시 기준, 오탐 포함");
        result.put("summary", summary);
        result.put("byRisk", statsMapper.statsByColumn("RISK_LVL_CD", from, to, prkMngId));
        result.put("bySituation", statsMapper.statsByColumn("STTN_CD", from, to, prkMngId));
        result.put("byStatus", statsMapper.statsByColumn("PRCS_STTS_CD", from, to, prkMngId));
        result.put("byLot", statsMapper.statsByLot(from, to));
        result.put("daily", statsMapper.statsDaily(from, to, prkMngId));
        result.put("hourly", statsMapper.statsHourly(from, to, prkMngId));
        return result;
    }

    public Map<String, Object> dashboard() {
        LocalDate today = LocalDate.now();
        LocalDateTime from = today.atStartOfDay();
        LocalDateTime to = today.plusDays(1).atStartOfDay();
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("summary", statsMapper.statsProcessingTime(from, to, null));
        result.put("byRisk", statsMapper.statsByColumn("RISK_LVL_CD", from, to, null));
        result.put("hourly", statsMapper.statsHourly(from, to, null));
        result.put("pending", incidentMapper.selectPending(DASHBOARD_PENDING_LIMIT));
        result.put("openTotal", countOpen(to));
        List<Map<String, Object>> openByRisk = statsMapper.statsOpenByRisk(from);
        result.put("openByRisk", openByRisk);
        result.put("openBefore", openByRisk.stream().mapToLong(r -> ((Number) r.get("beforeCnt")).longValue()).sum());
        result.put("chargerErrorCnt", chargerService.countAbnormal());
        result.put("asOf", LocalDateTime.now());
        return result;
    }

    private long countOpen(LocalDateTime to) {
        return statsMapper.statsByColumn("PRCS_STTS_CD", ALL_TIME, to, null).stream()
                .filter(r -> Codes.isOpenIncident(String.valueOf(r.get("code"))))
                .mapToLong(r -> ((Number) r.get("cnt")).longValue()).sum();
    }

    private static double number(Object value) {
        return value instanceof Number n ? n.doubleValue() : 0;
    }

    private static double round1(double v) {
        return Math.round(v * 10) / 10.0;
    }
}
