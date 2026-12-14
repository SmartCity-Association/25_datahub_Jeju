package net.jwsi.datahub.ingest.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;

import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import net.jwsi.datahub.common.util.DateTimes;
import net.jwsi.datahub.config.DatahubProperties;
import net.jwsi.datahub.ingest.vo.RawEvent;
import net.jwsi.datahub.risk.RiskCodes;
import net.jwsi.datahub.situation.vo.NormEvent;

@Component
@RequiredArgsConstructor
class EventNormalizer {
    private static final BigDecimal PERCENT = BigDecimal.valueOf(100);

    private final DatahubProperties properties;

    NormEvent normalize(RawEvent raw, String requestJson, String evtTypeCd) {
        String sourceType = raw.getSensorKind().sourceType();
        NormEvent e = NormEvent.of(sourceType, evtTypeCd, raw.getOcrnDt());
        e.setSouEvtId(raw.getEvtNo());
        e.setDvcMngNo(raw.getDvcMngNo());
        e.setDvcNm(raw.getDvcNm());
        e.locate(raw.getPrkMngId(), raw.getZoneId(), raw.getZoneNm());
        e.setRcptnDt(raw.getRcptnDt());
        e.setOrgnlEvtJson(requestJson);

        long delaySec = Math.abs(Duration.between(raw.getOcrnDt(), raw.getRcptnDt()).getSeconds());
        e.setQltySttsCd(delaySec > properties.getRisk().getDelayDegradeSec() ? RiskCodes.DEGRADED : RiskCodes.GOOD);

        switch (sourceType) {
            case RiskCodes.CO2 -> {
                e.setEvtVal(raw.getCoCncn());
                e.setEvtUnitCd("ppm");
                e.setReptNmtm(1);
                e.setDpcnId(sourceType + ":" + raw.getDvcMngNo() + ":" + raw.getOcrnDt().format(DateTimes.COMPACT));
            }
            case RiskCodes.SOUND -> {
                if (raw.getSmlrtRt() != null) {
                    e.setSimlrtyVal(raw.getSmlrtRt().divide(PERCENT, 4, RoundingMode.HALF_UP));
                }
                String similarity = e.getSimlrtyVal() == null ? "-"
                        : e.getSimlrtyVal().stripTrailingZeros().toPlainString();
                e.setDpcnId(sourceType + ":" + raw.getDvcMngNo() + ":" + evtTypeCd + ":" + similarity);
            }
            default -> e.setDpcnId(sourceType + ":" + raw.getDvcMngNo() + ":" + evtTypeCd);
        }
        return e;
    }
}
