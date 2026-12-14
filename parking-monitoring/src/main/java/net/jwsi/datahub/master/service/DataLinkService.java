package net.jwsi.datahub.master.service;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;

import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import net.jwsi.datahub.common.code.Codes;
import net.jwsi.datahub.common.util.Texts;
import net.jwsi.datahub.config.DatahubProperties;
import net.jwsi.datahub.master.mapper.DataLinkMapper;
import net.jwsi.datahub.master.vo.DataLink;

@Service
@RequiredArgsConstructor
public class DataLinkService {
    private static final int MAX_ERROR_LENGTH = 2000;

    private final DataLinkMapper dataLinkMapper;
    private final DatahubProperties properties;
    private final Map<String, Map<String, String>> jobErrors = new ConcurrentHashMap<>();

    public List<DataLink> list(String linkDataTypeCd, String linkSttsCd, String linkInfoNm) {
        return dataLinkMapper.selectDataLinkList(linkDataTypeCd, linkSttsCd, linkInfoNm, realtimePolling());
    }

    boolean realtimePolling() {
        DatahubProperties.Datamart datamart = properties.getDatamart();
        return datamart.isEnabled() && !Texts.isBlank(datamart.getUrl())
                && Stream.of(datamart.getVideoEventQuery(), datamart.getSoundEventQuery(), datamart.getCo2EventQuery())
                        .anyMatch(q -> !Texts.isBlank(q));
    }

    public void markEventReceived(String prkMngId) {
        dataLinkMapper.updateEventLinkDt(prkMngId, properties.getSystemUserId());
    }

    public void report(String linkDataTypeCd, String job, String error) {
        Map<String, String> errors = jobErrors.computeIfAbsent(linkDataTypeCd, k -> new ConcurrentHashMap<>());
        if (error == null) {
            errors.remove(job);
        } else {
            errors.put(job, error);
        }
        String joined = String.join(" / ", new TreeMap<>(errors).values());
        updateStatus(linkDataTypeCd, joined.isEmpty() ? Codes.LINK_NORMAL : Codes.LINK_ERROR,
                joined.isEmpty() ? null : joined);
    }

    public void updateStatus(String linkDataTypeCd, String linkSttsCd, String errCn) {
        dataLinkMapper.updateLinkStatus(linkDataTypeCd, linkSttsCd, Texts.truncate(errCn, MAX_ERROR_LENGTH),
                properties.getSystemUserId());
    }
}
