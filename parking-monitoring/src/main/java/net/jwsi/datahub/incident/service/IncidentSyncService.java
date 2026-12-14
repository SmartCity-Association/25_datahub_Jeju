package net.jwsi.datahub.incident.service;

import java.util.Comparator;
import java.util.List;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.jwsi.datahub.common.code.Codes;
import net.jwsi.datahub.config.DatahubProperties;
import net.jwsi.datahub.incident.dto.IncidentNotice;
import net.jwsi.datahub.incident.mapper.IncidentMapper;
import net.jwsi.datahub.incident.vo.FinalEvent;
import net.jwsi.datahub.risk.RiskCodes;
import net.jwsi.datahub.risk.RiskGrade;
import net.jwsi.datahub.situation.vo.NormEvent;
import net.jwsi.datahub.situation.vo.Situation;

@Slf4j
@Service
@RequiredArgsConstructor
public class IncidentSyncService {
    private final IncidentMapper incidentMapper;
    private final DatahubProperties properties;
    private final ApplicationEventPublisher events;

    public void syncFromSituation(Situation s, List<NormEvent> linked, RiskGrade grade) {
        FinalEvent existing = incidentMapper.selectBySituation(s.getSttnId());
        if (existing != null && !Codes.isOpenIncident(existing.getPrcsSttsCd())) {
            return;
        }
        RiskGrade previous = existing == null ? null : RiskGrade.ofCode(existing.getRiskLvlCd());
        RiskGrade level = previous != null && previous.ordinal() > grade.ordinal() ? previous : grade;

        FinalEvent f = existing == null ? new FinalEvent() : existing;
        f.setSttnId(s.getSttnId());
        f.setZoneId(s.getZoneId());
        f.setSttnCd(s.getSttnCd());
        f.setRiskLvlCd(level.code());
        f.setOcrnDt(s.getFrstOcrnDt());
        f.setVideoEvtNo(latestSource(linked, RiskCodes.VURIX));
        f.setSndEvtNo(latestSource(linked, RiskCodes.SOUND));
        f.setCoEvtNo(latestSource(linked, RiskCodes.CO2));
        if (existing == null) {
            f.setPrcsSttsCd(Codes.PRCS_RECEIPT);
            f.setRgtrId(properties.getSystemUserId());
            incidentMapper.insertFinalEvent(f);
            events.publishEvent(IncidentNotice.occurred(f.getFnlevtNo()));
            log.info("최종 이벤트 생성 #{} - {} {}", f.getFnlevtNo(), s.getSttnNm(), level.label());
        } else {
            f.setMdfrId(properties.getSystemUserId());
            incidentMapper.updateFromSituation(f);
            if (previous == null || level.ordinal() > previous.ordinal()) {
                log.info("최종 이벤트 격상 #{} - {} {}{}", f.getFnlevtNo(), s.getSttnNm(), level.label(),
                        previous == null ? "" : " (" + previous.label() + "->" + level.label() + ")");
            }
        }
    }

    private static Long latestSource(List<NormEvent> linked, String sourceType) {
        return linked.stream().filter(e -> sourceType.equals(e.getSouEvtTypeCd()))
                .max(Comparator.comparing(NormEvent::getEvtOcrnDt, Comparator.nullsFirst(Comparator.naturalOrder()))
                        .thenComparing(NormEvent::getEvtId))
                .map(NormEvent::getSouEvtId).orElse(null);
    }
}
