package net.jwsi.datahub.ingest.scheduler;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.dao.InvalidDataAccessApiUsageException;

import net.jwsi.datahub.config.DatahubProperties;
import net.jwsi.datahub.incident.dto.IncidentNotice;
import net.jwsi.datahub.incident.mapper.IncidentMapper;
import net.jwsi.datahub.incident.vo.IncidentNoticeRow;
import net.jwsi.datahub.ingest.client.DatamartClient;

class DatamartIncidentPushTest {
    private static final LocalDateTime OCCURRED = LocalDateTime.of(2026, 11, 13, 10, 0, 0);

    private final DatamartClient datamart = mock(DatamartClient.class);
    private final IncidentMapper incidents = mock(IncidentMapper.class);
    private final DatamartIncidentPush push = new DatamartIncidentPush(datamart, incidents, new DatahubProperties());

    private static IncidentNoticeRow row(long no, String status) {
        IncidentNoticeRow r = new IncidentNoticeRow();
        r.setFnlevtNo(no);
        r.setPrkMngId("63083-11191-00004-00-1");
        r.setPkltNm("노형 제5 공영주차장");
        r.setZoneId("63083-11191-00004-00-1_1F_Z01");
        r.setZoneNm("1층 전기차충전구역");
        r.setDvcMngNo("N5-1F-CAM-01");
        r.setDvcNm("노형 제5_1F(방범)");
        r.setSttnCd("02");
        r.setRiskLvlCd("04");
        r.setRiskScr(100);
        r.setPrcsSttsCd(status);
        r.setOcrnDt(OCCURRED);
        return r;
    }

    private void enabled() {
        when(datamart.incidentPushEnabled()).thenReturn(true);
        when(incidents.selectNotice(any())).thenAnswer(i -> row(i.getArgument(0), "01"));
    }

    @Test
    void occurrenceRowCarriesPlaceDeviceTypeAndContent() {
        Map<String, Object> p = DatamartIncidentPush.params(row(7, "01"), IncidentNotice.occurred(7L), OCCURRED.plusSeconds(3));

        assertThat(p).containsEntry("fnlevtNo", 7L).containsEntry("evtSttsCd", "01").containsEntry("evtSttsNm", "발생")
                .containsEntry("pkltNm", "노형 제5 공영주차장").containsEntry("dvcMngNo", "N5-1F-CAM-01")
                .containsEntry("dvcNm", "노형 제5_1F(방범)").containsEntry("sttnNm", "일반 화재·연기")
                .containsEntry("riskLvlNm", "심각").containsEntry("ocrnDt", Timestamp.valueOf(OCCURRED))
                .containsEntry("loadDt", Timestamp.valueOf(OCCURRED.plusSeconds(3)))
                .containsEntry("evtCn", "노형 제5 공영주차장 1층 전기차충전구역 일반 화재·연기 발생 (위험 단계 심각, 100점)");
        assertThat(p.get("rlseDt")).isNull();
        assertThat(p.get("prcsRsltNm")).isNull();
    }

    @Test
    void releaseRowCarriesReleaseTimeAndResult() {
        IncidentNoticeRow closed = row(7, "04");
        closed.setCmptnDt(OCCURRED.plusMinutes(5));

        Map<String, Object> p = DatamartIncidentPush.params(closed, IncidentNotice.released(7L), OCCURRED.plusMinutes(6));

        assertThat(p).containsEntry("evtSttsCd", "02").containsEntry("evtSttsNm", "해제")
                .containsEntry("rlseDt", Timestamp.valueOf(OCCURRED.plusMinutes(5))).containsEntry("prcsRsltNm", "오탐")
                .containsEntry("evtCn", "노형 제5 공영주차장 1층 전기차충전구역 일반 화재·연기 해제 (오탐 처리)");
    }

    @Test
    void placeDoesNotRepeatTheLotName() {
        assertThat(DatamartIncidentPush.place("노형 제5", "노형 제5 공영주차장 1층 전기차충전구역")).isEqualTo("노형 제5 공영주차장 1층 전기차충전구역");
        assertThat(DatamartIncidentPush.place("노형 제5 공영주차장", "1층 전기차충전구역")).isEqualTo("노형 제5 공영주차장 1층 전기차충전구역");
        assertThat(DatamartIncidentPush.place("노형 제5", null)).isEqualTo("노형 제5");
    }

    @Test
    void nothingQueuedWhenInsertNotConfigured() {
        push.onNotice(IncidentNotice.occurred(1L));
        push.push();

        assertThat(push.pendingCount()).isZero();
        verify(datamart, never()).insertIncident(any());
    }

    @Test
    void failedInsertRetriedNextCycleInOrder() {
        enabled();
        when(datamart.insertIncident(any())).thenThrow(new IllegalStateException("down")).thenReturn(1);
        push.onNotice(IncidentNotice.occurred(1L));
        push.onNotice(IncidentNotice.released(1L));

        push.push();
        assertThat(push.pendingCount()).isEqualTo(2);

        push.push();
        assertThat(push.pendingCount()).isZero();
        verify(datamart, times(2)).insertIncident(argThat(p -> "01".equals(p.get("evtSttsCd"))));
        verify(datamart, times(1)).insertIncident(argThat(p -> "02".equals(p.get("evtSttsCd"))));
    }

    @Test
    void duplicateIsTreatedAsLoadedAndUnloadableRowIsDropped() {
        enabled();
        when(datamart.insertIncident(any())).thenThrow(new DuplicateKeyException("exists"))
                .thenThrow(new DataIntegrityViolationException("too long")).thenReturn(1);
        push.onNotice(IncidentNotice.occurred(1L));
        push.onNotice(IncidentNotice.occurred(2L));
        push.onNotice(IncidentNotice.occurred(3L));

        push.push();

        assertThat(push.pendingCount()).isZero();
        verify(datamart, times(3)).insertIncident(any());
    }

    @Test
    void pendingQueueIsBounded() {
        when(datamart.incidentPushEnabled()).thenReturn(true);
        for (long i = 0; i < DatamartIncidentPush.MAX_PENDING + 5; i++) {
            push.onNotice(IncidentNotice.occurred(i));
        }
        assertThat(push.pendingCount()).isEqualTo(DatamartIncidentPush.MAX_PENDING);
    }

    @Test
    void noticesMissingAfterRestartAreQueuedOnce() {
        enabled();
        when(datamart.incidentRecoveryEnabled()).thenReturn(true);
        when(incidents.selectNoticesSince(any())).thenReturn(List.of(row(1, "03"), row(2, "01")));
        when(datamart.existingIncidents(List.of(1L, 2L))).thenReturn(List.of("1:01"));

        push.push();
        push.push();

        assertThat(push.pendingCount()).isZero();
        verify(datamart, times(1)).insertIncident(argThat(p -> Long.valueOf(1).equals(p.get("fnlevtNo")) && "02".equals(p.get("evtSttsCd"))));
        verify(datamart, times(1)).insertIncident(argThat(p -> Long.valueOf(2).equals(p.get("fnlevtNo")) && "01".equals(p.get("evtSttsCd"))));
        verify(datamart, times(2)).insertIncident(any());
        verify(incidents, times(1)).selectNoticesSince(any());
    }

    @Test
    void failedRecoveryCheckWaitsAndWrongLookupIsNotRetried() {
        enabled();
        when(datamart.incidentRecoveryEnabled()).thenReturn(true);
        when(incidents.selectNoticesSince(any())).thenReturn(List.of(row(1, "01")));
        when(datamart.existingIncidents(any())).thenThrow(new IllegalStateException("down"));

        push.push();
        push.push();
        verify(incidents, times(1)).selectNoticesSince(any());

        DatamartIncidentPush other = new DatamartIncidentPush(datamart, incidents, new DatahubProperties());
        other.recoverRetryMs = 0;
        doThrow(new InvalidDataAccessApiUsageException("no value for :ids")).when(datamart).existingIncidents(any());
        other.push();
        other.push();
        verify(incidents, times(2)).selectNoticesSince(any());
        verify(datamart, never()).insertIncident(any());
    }
}
