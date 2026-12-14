package net.jwsi.datahub.ingest.service;

import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.jwsi.datahub.common.api.ApiException;
import net.jwsi.datahub.common.code.SensorKind;
import net.jwsi.datahub.common.util.DateTimes;
import net.jwsi.datahub.ingest.mapper.RawEventMapper;
import net.jwsi.datahub.ingest.vo.RawEvent;
import net.jwsi.datahub.ingest.vo.RawEventSearch;
import net.jwsi.datahub.master.service.DataLinkService;
import net.jwsi.datahub.master.service.DeviceService;
import net.jwsi.datahub.master.vo.Device;

@Slf4j
@Service
@RequiredArgsConstructor
public class RawEventService {
    private final RawEventMapper rawEventMapper;
    private final DeviceService deviceService;
    private final DataLinkService dataLinkService;

    public List<RawEvent> list(RawEventSearch search) {
        return rawEventMapper.selectList(search);
    }

    public long count(RawEventSearch search) {
        return rawEventMapper.countList(search);
    }

    public LocalDateTime lastOccurredAt(SensorKind kind) {
        return rawEventMapper.selectLastOcrnDt(kind.name());
    }

    public List<RawEvent> bySituation(String sttnId) {
        return rawEventMapper.selectBySituation(sttnId);
    }

    public RawEvent receive(SensorKind kind, String prkMngId, String dvcMngNo, String occurredAt) {
        Device device = acceptableDevice(kind, prkMngId, dvcMngNo);
        RawEvent raw = new RawEvent();
        raw.setSensorKind(kind);
        raw.setZoneId(device.getZoneId());
        raw.setZoneNm(device.getZoneNm());
        raw.setPrkMngId(device.getPrkMngId());
        raw.setPkltNm(device.getPkltNm());
        raw.setDvcMngNo(dvcMngNo);
        raw.setDvcNm(device.getDvcNm());
        raw.setOcrnDt(parseOccurredAt(occurredAt));
        raw.setRcptnDt(LocalDateTime.now());
        deviceService.markReceived(dvcMngNo, raw.getRcptnDt());
        return raw;
    }

    public void store(RawEvent raw) {
        SensorKind kind = raw.getSensorKind();
        switch (kind) {
            case VIDEO -> rawEventMapper.insertVideo(raw);
            case SOUND -> rawEventMapper.insertSound(raw);
            case CO2 -> rawEventMapper.insertCo2(raw);
        }
        dataLinkService.markEventReceived(raw.getPrkMngId());
        log.info("{} 이벤트 저장 #{} - {}, 발생 {}", kind.label(), raw.getEvtNo(), raw.getZoneNm(), raw.getOcrnDt());
    }

    private Device acceptableDevice(SensorKind kind, String prkMngId, String dvcMngNo) {
        Device device = deviceService.find(dvcMngNo);
        if (device == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "등록되지 않은 장치: " + dvcMngNo);
        }
        if (prkMngId != null && !prkMngId.isBlank() && !prkMngId.equals(device.getPrkMngId())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "해당 주차장에 등록되지 않은 장치: " + dvcMngNo);
        }
        if (!kind.acceptsDevice(device.getDvcTypeCd())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, kind.label() + " 이벤트를 보낼 수 없는 장치유형: " + dvcMngNo);
        }
        if (!"Y".equals(device.getOperYn())) {
            throw new ApiException(HttpStatus.CONFLICT, "운영 중지된 장치: " + dvcMngNo);
        }
        return device;
    }

    private static LocalDateTime parseOccurredAt(String value) {
        try {
            return DateTimes.parseIso(value);
        } catch (DateTimeParseException e) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "일시 형식 오류(yyyy-MM-ddTHH:mm:ss): " + value);
        }
    }
}
