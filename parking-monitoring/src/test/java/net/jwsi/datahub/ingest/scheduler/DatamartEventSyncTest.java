package net.jwsi.datahub.ingest.scheduler;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.dao.QueryTimeoutException;

import net.jwsi.datahub.common.code.SensorKind;
import net.jwsi.datahub.config.DatahubProperties;
import net.jwsi.datahub.ingest.client.DatamartClient;
import net.jwsi.datahub.ingest.dto.CctvEventRequest;
import net.jwsi.datahub.ingest.service.EventIngestService;
import net.jwsi.datahub.ingest.service.RawEventService;

class DatamartEventSyncTest {
    private static final String QUERY = "SELECT 1";

    private final DatamartClient datamart = mock(DatamartClient.class);
    private final EventIngestService ingest = mock(EventIngestService.class);
    private final RawEventService raw = mock(RawEventService.class);
    private final DatamartEventSync sync = new DatamartEventSync(datamart, ingest, raw, null, new DatahubProperties());

    private static Map<String, Object> row(String cctv, LocalDateTime at) {
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("PRKPLCE_NO", "P1");
        row.put("CCTV_NO", cctv);
        row.put("EVENT_CD", "E1");
        row.put("SVRITY_GRAD", "1");
        row.put("OCCR_DT", Timestamp.valueOf(at));
        return row;
    }

    @Test
    void lateRowInsideOverlapIsStoredOnceAndKnownRowsAreSkipped() {
        LocalDateTime base = LocalDateTime.now().minusMinutes(5).withNano(0);
        Map<String, Object> first = row("C1", base);
        Map<String, Object> second = row("C2", base.plusSeconds(30));
        Map<String, Object> late = row("C3", base.plusSeconds(10));
        when(datamart.events(eq(QUERY), any())).thenReturn(List.of(first, second)).thenReturn(List.of(late, second))
                .thenReturn(List.of(late, second));

        sync.sync(SensorKind.VIDEO, QUERY);
        sync.sync(SensorKind.VIDEO, QUERY);
        sync.sync(SensorKind.VIDEO, QUERY);

        ArgumentCaptor<CctvEventRequest> stored = ArgumentCaptor.forClass(CctvEventRequest.class);
        verify(ingest, times(3)).ingestCctv(stored.capture());
        assertThat(stored.getAllValues()).extracting(CctvEventRequest::getCctvNo).containsExactly("C1", "C2", "C3");

        ArgumentCaptor<LocalDateTime> from = ArgumentCaptor.forClass(LocalDateTime.class);
        verify(datamart, times(3)).events(eq(QUERY), from.capture());
        assertThat(from.getAllValues().get(1)).isEqualTo(base.plusSeconds(30).minusSeconds(60));
    }

    @Test
    void overlapNeverGoesBehindWhatWasStoredBeforeStart() {
        LocalDateTime stored = LocalDateTime.now().minusMinutes(5).withNano(0);
        when(raw.lastOccurredAt(SensorKind.VIDEO)).thenReturn(stored);
        when(datamart.events(eq(QUERY), any())).thenReturn(List.of(row("C1", stored.plusSeconds(5))))
                .thenReturn(List.of());

        sync.sync(SensorKind.VIDEO, QUERY);
        sync.sync(SensorKind.VIDEO, QUERY);

        ArgumentCaptor<LocalDateTime> from = ArgumentCaptor.forClass(LocalDateTime.class);
        verify(datamart, times(2)).events(eq(QUERY), from.capture());
        assertThat(from.getAllValues()).containsExactly(stored, stored);
    }

    @Test
    void rowFarInTheFutureIsSkippedAndDoesNotHoldBackLaterRows() {
        LocalDateTime base = LocalDateTime.now().minusMinutes(5).withNano(0);
        Map<String, Object> future = row("F1", LocalDateTime.now().plusHours(9).withNano(0));
        Map<String, Object> first = row("C1", base);
        Map<String, Object> next = row("C2", base.plusSeconds(20));
        when(datamart.events(eq(QUERY), any())).thenReturn(List.of(first, future))
                .thenReturn(List.of(next, future));

        sync.sync(SensorKind.VIDEO, QUERY);
        sync.sync(SensorKind.VIDEO, QUERY);

        ArgumentCaptor<CctvEventRequest> stored = ArgumentCaptor.forClass(CctvEventRequest.class);
        verify(ingest, times(2)).ingestCctv(stored.capture());
        assertThat(stored.getAllValues()).extracting(CctvEventRequest::getCctvNo).containsExactly("C1", "C2");

        ArgumentCaptor<LocalDateTime> from = ArgumentCaptor.forClass(LocalDateTime.class);
        verify(datamart, times(2)).events(eq(QUERY), from.capture());
        assertThat(from.getAllValues().get(1)).isEqualTo(base.minusSeconds(60));
    }

    @Test
    void rowThatFailedOnConnectionIsReadAgain() {
        LocalDateTime base = LocalDateTime.now().minusMinutes(5).withNano(0);
        Map<String, Object> only = row("C1", base);
        when(datamart.events(eq(QUERY), any())).thenReturn(List.of(only));
        doThrow(new QueryTimeoutException("db")).doNothing().when(ingest).ingestCctv(any());

        try {
            sync.sync(SensorKind.VIDEO, QUERY);
        } catch (QueryTimeoutException expected) {
            assertThat(expected).hasMessage("db");
        }
        sync.sync(SensorKind.VIDEO, QUERY);

        verify(ingest, times(2)).ingestCctv(any());
    }
}
