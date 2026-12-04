package net.jwsi.datahub.ingest.service;

import java.math.BigDecimal;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.jwsi.datahub.common.api.ApiException;
import net.jwsi.datahub.common.code.SensorKind;
import net.jwsi.datahub.common.util.JsonWriter;
import net.jwsi.datahub.common.util.Texts;
import net.jwsi.datahub.ingest.dto.CctvEventRequest;
import net.jwsi.datahub.ingest.dto.Co2InformationRequest;
import net.jwsi.datahub.ingest.dto.SoundEventRequest;
import net.jwsi.datahub.ingest.vo.RawEvent;
import net.jwsi.datahub.master.service.SysCodeService;
import net.jwsi.datahub.risk.RiskCodeMapper;
import net.jwsi.datahub.situation.service.SituationService;

@Slf4j
@Service
@RequiredArgsConstructor
public class EventIngestService {
    private static final String KEEP_ALIVE = "KEEP_ALIVE";
    private static final String CO2_TYPE = "CO2_CONCENTRATION";

    private final RawEventService rawEventService;
    private final SysCodeService sysCodeService;
    private final EventNormalizer normalizer;
    private final RiskCodeMapper codeMapper;
    private final SituationService situationService;
    private final JsonWriter jsonWriter;

    public void ingestCctv(CctvEventRequest req) {
        requireCode("VIDEO_EVT_TYPE_CD", req.getEventCd(), "CCTV 이벤트 코드");
        RawEvent raw = rawEventService.receive(SensorKind.VIDEO, req.getPrkplceNo(), req.getCctvNo(),
                req.getOccrDt());
        raw.setEvtTypeCd(req.getEventCd());
        String evtTypeCd = codeMapper.eventType(SensorKind.VIDEO.sourceType(), req.getEventCd());
        process(raw, req, evtTypeCd, "eventCd=" + req.getEventCd());
    }

    public void ingestSound(SoundEventRequest req) {
        requireCode("SND_EVT_TYPE_CD", req.getSoundTyCd(), "음성 분류 코드");
        RawEvent raw = rawEventService.receive(SensorKind.SOUND, req.getPrkplceNo(), req.getSensrNo(),
                req.getOccrDt());
        BigDecimal smlrt = Texts.isBlank(req.getSmlrtRt()) ? null : decimal(req.getSmlrtRt(), "smlrtRt");
        raw.setEvtTypeCd(req.getSoundTyCd());
        raw.setDrctCd(Texts.isBlank(req.getDrctCd()) ? null : req.getDrctCd());
        raw.setSmlrtRt(smlrt);
        String evtTypeCd = codeMapper.eventType(SensorKind.SOUND.sourceType(), req.getSoundTyCd());
        process(raw, req, evtTypeCd,
                "soundTyCd=" + req.getSoundTyCd() + (smlrt == null ? ", 유사도 없음" : ", 유사도 " + smlrt));
    }

    public void ingestCo2(Co2InformationRequest req) {
        RawEvent raw = rawEventService.receive(SensorKind.CO2, req.getPrkplceNo(), req.getSensrNo(),
                req.getReferenceDt());
        raw.setCoCncn(decimal(req.getCo2(), "co2"));
        process(raw, req, CO2_TYPE, "co2=" + req.getCo2() + "ppm");
    }

    private void process(RawEvent raw, Object request, String evtTypeCd, String summary) {
        SensorKind kind = raw.getSensorKind();
        String requestJson = jsonWriter.write(request);
        log.info("{} 이벤트 수신 ({}) - {}", kind.label(), raw.getDvcNm(), summary);
        rawEventService.store(raw);
        if (KEEP_ALIVE.equals(evtTypeCd)) {
            return;
        }
        situationService.accept(normalizer.normalize(raw, requestJson, evtTypeCd));
    }

    private void requireCode(String group, String code, String label) {
        if (!sysCodeService.exists(group, code)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "정의되지 않은 " + label + ": " + code);
        }
    }

    private static BigDecimal decimal(String value, String field) {
        try {
            return new BigDecimal(value.trim());
        } catch (NumberFormatException e) {
            throw new ApiException(HttpStatus.BAD_REQUEST, field + " 숫자 형식 오류: " + value);
        }
    }
}
