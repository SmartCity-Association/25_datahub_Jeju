package net.jwsi.datahub.ingest.scheduler;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;

import net.jwsi.datahub.common.code.Codes;
import net.jwsi.datahub.config.DatahubProperties;
import net.jwsi.datahub.ingest.client.DatamartClient;
import net.jwsi.datahub.ingest.mapper.ParkingSyncMapper;
import net.jwsi.datahub.master.service.DataLinkService;

class ParkingSyncTest {
    private static final String QUERY = "SELECT 1";

    private final DatamartClient datamart = mock(DatamartClient.class);
    private final ParkingSyncMapper mapper = mock(ParkingSyncMapper.class);
    private final DataLinkService links = mock(DataLinkService.class);
    private final ParkingSync sync = new ParkingSync(datamart, mapper, links, new DatahubProperties());

    @Test
    void rowThatCannotBeSavedIsSkippedAndTheRestIsApplied() {
        when(datamart.usable(QUERY)).thenReturn(true);
        when(mapper.selectParkingIds()).thenReturn(List.of("A", "B"));
        when(datamart.parking(eq(QUERY), any())).thenReturn(List.of(
                Map.of("PRK_MNG_ID", "A", "PRK_CMPRT_CO", 10),
                Map.of("PRK_MNG_ID", "B", "PRK_CMPRT_CO", 20)));
        List<Object> saved = new ArrayList<>();

        sync.run("실시간정보", QUERY, Map.of("PRK_CMPRT_CO", 0), true, values -> {
            if ("A".equals(values.get("PRK_MNG_ID"))) {
                throw new DataIntegrityViolationException("bad row");
            }
            saved.add(values.get("PRK_MNG_ID"));
            return 1;
        });

        assertThat(saved).containsExactly("B");
        verify(mapper).insertSyncHistory(ParkingSync.RESULT_SUCCESS, 1, null);
        verify(links).report(Codes.LINK_TYPE_PARKING, "실시간정보", null);
    }

    @Test
    void failedQueryIsReportedForThatJobOnly() {
        when(datamart.usable(QUERY)).thenReturn(true);
        when(mapper.selectParkingIds()).thenReturn(List.of("A"));
        when(datamart.parking(eq(QUERY), any())).thenThrow(new IllegalStateException("down"));

        sync.run("운영정보", QUERY, Map.of("PRK_CMPRT_CO", 0), false, values -> 1);

        verify(links).report(Codes.LINK_TYPE_PARKING, "운영정보", "공영주차장 운영정보 연계 실패(IllegalStateException)");
    }

    @Test
    void everyRowRejectedIsReportedAsFailure() {
        when(datamart.usable(QUERY)).thenReturn(true);
        when(mapper.selectParkingIds()).thenReturn(List.of("A", "B"));
        when(datamart.parking(eq(QUERY), any())).thenReturn(List.of(
                Map.of("PRK_MNG_ID", "A", "PRK_CMPRT_CO", 10),
                Map.of("PRK_MNG_ID", "B", "PRK_CMPRT_CO", 20)));

        sync.run("시설정보", QUERY, Map.of("PRK_CMPRT_CO", 0), false, values -> {
            throw new DataIntegrityViolationException("bad row");
        });

        verify(mapper).insertSyncHistory(ParkingSync.RESULT_FAIL, 0, "공영주차장 시설정보 반영 실패(2건 모두 저장 불가)");
        verify(links).report(Codes.LINK_TYPE_PARKING, "시설정보", "공영주차장 시설정보 반영 실패(2건 모두 저장 불가)");
    }

    @Test
    void noMatchingRowsIsStillSuccess() {
        when(datamart.usable(QUERY)).thenReturn(true);
        when(mapper.selectParkingIds()).thenReturn(List.of("A"));
        when(datamart.parking(eq(QUERY), any())).thenReturn(List.of(Map.of("PRK_MNG_ID", "ZZ", "PRK_CMPRT_CO", 1)));

        sync.run("실시간정보", QUERY, Map.of("PRK_CMPRT_CO", 0), true, values -> 1);

        verify(mapper).insertSyncHistory(ParkingSync.RESULT_SUCCESS, 0, null);
        verify(links).report(Codes.LINK_TYPE_PARKING, "실시간정보", null);
    }
}
