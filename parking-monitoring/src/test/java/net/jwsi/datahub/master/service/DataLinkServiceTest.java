package net.jwsi.datahub.master.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;

import org.junit.jupiter.api.Test;
import org.mockito.InOrder;

import net.jwsi.datahub.common.code.Codes;
import net.jwsi.datahub.config.DatahubProperties;
import net.jwsi.datahub.master.mapper.DataLinkMapper;

class DataLinkServiceTest {

    private static DataLinkService service(boolean enabled, String url, String videoQuery) {
        DatahubProperties properties = new DatahubProperties();
        properties.getDatamart().setEnabled(enabled);
        properties.getDatamart().setUrl(url);
        properties.getDatamart().setVideoEventQuery(videoQuery);
        return new DataLinkService(null, properties);
    }

    @Test
    void realtimeRowsJudgedOnlyWhenEventsArePolled() {
        assertThat(service(true, "jdbc:postgresql://192.0.2.15:5432/dm", "SELECT 1").realtimePolling()).isTrue();
        assertThat(service(false, "jdbc:postgresql://192.0.2.15:5432/dm", "SELECT 1").realtimePolling()).isFalse();
        assertThat(service(true, "", "SELECT 1").realtimePolling()).isFalse();
        assertThat(service(true, "jdbc:postgresql://192.0.2.15:5432/dm", " ").realtimePolling()).isFalse();
    }

    @Test
    void errorOfOneJobIsKeptUntilThatJobRecovers() {
        DataLinkMapper mapper = mock(DataLinkMapper.class);
        DataLinkService service = new DataLinkService(mapper, new DatahubProperties());

        service.report(Codes.LINK_TYPE_CHARGER, "info", "충전소 정보 연계 실패");
        service.report(Codes.LINK_TYPE_CHARGER, "status", null);
        service.report(Codes.LINK_TYPE_CHARGER, "info", null);

        InOrder order = inOrder(mapper);
        order.verify(mapper, times(2)).updateLinkStatus(eq(Codes.LINK_TYPE_CHARGER), eq(Codes.LINK_ERROR),
                eq("충전소 정보 연계 실패"), any());
        order.verify(mapper).updateLinkStatus(eq(Codes.LINK_TYPE_CHARGER), eq(Codes.LINK_NORMAL), isNull(), any());
    }
}
