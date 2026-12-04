package net.jwsi.datahub.ingest.scheduler;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.ToIntFunction;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.jwsi.datahub.common.code.Codes;
import net.jwsi.datahub.common.util.Texts;
import net.jwsi.datahub.config.DatahubProperties;
import net.jwsi.datahub.ingest.client.DatamartClient;
import net.jwsi.datahub.ingest.mapper.ParkingSyncMapper;
import net.jwsi.datahub.master.service.DataLinkService;

@Slf4j
@Component
@RequiredArgsConstructor
public class ParkingSync {
    static final String RESULT_SUCCESS = "01";
    static final String RESULT_FAIL = "02";

    private static final Map<String, Integer> FACILITY = ordered(
            Map.entry("PRKPLCE_NM", 50),
            Map.entry("RDNMADR_NM", 100),
            Map.entry("LAT", 20),
            Map.entry("LOT", 20),
            Map.entry("PRK_CMPRT_CO", 0),
            Map.entry("CTPRVN_NM", 200),
            Map.entry("SIGUNGU_NM", 200),
            Map.entry("PRK_CHRG_SE_CD", 1),
            Map.entry("PRK_CHRG_SE_NM", 20),
            Map.entry("MNG_MTH_SE_CD", 1),
            Map.entry("MNG_MTH_SE_NM", 20));

    private static final Map<String, Integer> OPERATION = ordered(
            Map.entry("BSC_RND_TM", 0),
            Map.entry("SUN_OPER_BGNG_TM", 6),
            Map.entry("SUN_OPER_END_TM", 6),
            Map.entry("MON_OPER_BGNG_TM", 6),
            Map.entry("MON_OPER_END_TM", 6),
            Map.entry("TUE_OPER_BGNG_TM", 6),
            Map.entry("TUE_OPER_END_TM", 6),
            Map.entry("WED_OPER_BGNG_TM", 6),
            Map.entry("WED_OPER_END_TM", 6),
            Map.entry("THU_OPER_BGNG_TM", 6),
            Map.entry("THU_OPER_END_TM", 6),
            Map.entry("FRI_OPER_BGNG_TM", 6),
            Map.entry("FRI_OPER_END_TM", 6),
            Map.entry("SAT_OPER_BGNG_TM", 6),
            Map.entry("SAT_OPER_END_TM", 6),
            Map.entry("HLDAY_OPER_BGNG_TM", 6),
            Map.entry("HLDAY_OPER_END_TM", 6),
            Map.entry("BSC_TM", 0),
            Map.entry("BSC_CHRG", 0),
            Map.entry("ADD_UNIT_TM", 0),
            Map.entry("ADD_UNIT_CHRG", 0),
            Map.entry("DAY_CHRG", 0),
            Map.entry("MT_CHRG", 0));

    private static final Map<String, Integer> REALTIME = ordered(
            Map.entry("PRK_CMPRT_CO", 0),
            Map.entry("PRK_POSBL_CMPRT_CO", 0));

    private final DatamartClient datamart;
    private final ParkingSyncMapper mapper;
    private final DataLinkService dataLinkService;
    private final DatahubProperties properties;

    @Scheduled(fixedDelayString = "${datahub.datamart.parking-facility-interval-ms:3600000}", initialDelay = 40000)
    public void facility() {
        run("시설정보", properties.getDatamart().getParkingFacilityQuery(), FACILITY, false, mapper::updateFacility);
    }

    @Scheduled(fixedDelayString = "${datahub.datamart.parking-operation-interval-ms:3600000}", initialDelay = 45000)
    public void operation() {
        run("운영정보", properties.getDatamart().getParkingOperationQuery(), OPERATION, false, mapper::upsertOperation);
    }

    @Scheduled(fixedDelayString = "${datahub.datamart.parking-realtime-interval-ms:300000}", initialDelay = 50000)
    public void realtime() {
        run("실시간정보", properties.getDatamart().getParkingRealtimeQuery(), REALTIME, true, mapper::upsertRealtime);
    }

    void run(String label, String query, Map<String, Integer> spec, boolean allRequired,
            ToIntFunction<Map<String, Object>> save) {
        if (!datamart.usable(query)) {
            return;
        }
        try {
            List<String> ids = mapper.selectParkingIds();
            if (ids.isEmpty()) {
                return;
            }
            List<Map<String, Object>> rows = datamart.parking(query, ids);
            Set<String> known = new HashSet<>(ids);
            int saved = 0;
            int rejected = 0;
            for (Map<String, Object> row : rows) {
                String id = Texts.trimToNull(row.get("PRK_MNG_ID"));
                if (id == null || !known.contains(id)) {
                    continue;
                }
                Map<String, Object> values = pick(row, spec);
                if (allRequired && values.containsValue(null)) {
                    continue;
                }
                values.put("PRK_MNG_ID", id);
                try {
                    if (save.applyAsInt(values) > 0) {
                        saved++;
                    }
                } catch (DataIntegrityViolationException e) {
                    rejected++;
                    log.warn("공영주차장 {} 반영 제외: {} ({})", label, id, e.getMostSpecificCause().getClass().getSimpleName());
                }
            }
            if (saved == 0 && rejected > 0) {
                String error = "공영주차장 " + label + " 반영 실패(" + rejected + "건 모두 저장 불가)";
                mapper.insertSyncHistory(RESULT_FAIL, 0, error);
                dataLinkService.report(Codes.LINK_TYPE_PARKING, label, error);
                log.warn("공영주차장 {} 연계: 조회 {}건, 반영 0건, 저장 불가 {}건", label, rows.size(), rejected);
                return;
            }
            mapper.insertSyncHistory(RESULT_SUCCESS, saved, null);
            dataLinkService.report(Codes.LINK_TYPE_PARKING, label, null);
            log.info("공영주차장 {} 연계: 조회 {}건, 반영 {}건", label, rows.size(), saved);
        } catch (RuntimeException e) {
            log.warn("공영주차장 {} 연계 실패", label, e);
            String error = "공영주차장 " + label + " 연계 실패(" + e.getClass().getSimpleName() + ")";
            try {
                mapper.insertSyncHistory(RESULT_FAIL, 0, error);
                dataLinkService.report(Codes.LINK_TYPE_PARKING, label, error);
            } catch (RuntimeException ignored) {
                log.warn("공영주차장 {} 연계 실패 기록 불가", label);
            }
        }
    }

    static Map<String, Object> pick(Map<String, Object> row, Map<String, Integer> spec) {
        Map<String, Object> values = new HashMap<>();
        spec.forEach((column, length) -> values.put(column,
                length == 0 ? integer(row.get(column)) : Texts.truncate(Texts.trimToNull(row.get(column)), length)));
        return values;
    }

    private static Integer integer(Object value) {
        if (value instanceof Number n) {
            return n.intValue();
        }
        String s = Texts.trimToNull(value);
        if (s == null) {
            return null;
        }
        try {
            return new BigDecimal(s).intValue();
        } catch (NumberFormatException e) {
            return null;
        }
    }

    @SafeVarargs
    private static Map<String, Integer> ordered(Map.Entry<String, Integer>... entries) {
        Map<String, Integer> map = new LinkedHashMap<>();
        for (Map.Entry<String, Integer> e : entries) {
            map.put(e.getKey(), e.getValue());
        }
        return map;
    }
}
