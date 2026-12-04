package net.jwsi.datahub.situation.service;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Set;

import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.jwsi.datahub.common.code.Codes;
import net.jwsi.datahub.config.DatahubProperties;
import net.jwsi.datahub.risk.EventScore;
import net.jwsi.datahub.risk.EventScorer;
import net.jwsi.datahub.risk.RiskCodeMapper;
import net.jwsi.datahub.risk.RiskCodes;
import net.jwsi.datahub.risk.RuleSet;
import net.jwsi.datahub.situation.mapper.NormEventMapper;
import net.jwsi.datahub.situation.vo.NormEvent;

@Slf4j
@Service
@RequiredArgsConstructor
public class NormEventService {
    private static final Set<String> EVALUATED = Set.of(Codes.EVT_SCORED, Codes.EVT_PENDING);

    private final NormEventMapper normEventMapper;
    private final EventScorer scorer;
    private final DatahubProperties properties;

    public boolean register(NormEvent event, RuleSet rules) {
        String note = score(event, rules);
        normEventMapper.insertEvent(event);
        log.info("정규화 이벤트 #{} {} - {}", event.getEvtId(), event.getEvtTypeCd(), summary(event, note));
        return EVALUATED.contains(event.getPrcsSttsCd()) && event.getZoneId() != null;
    }

    public boolean exists(String dpcnId) {
        return normEventMapper.countDpcn(dpcnId) > 0;
    }

    private String score(NormEvent event, RuleSet rules) {
        boolean co2 = RiskCodes.CO2.equals(event.getSouEvtTypeCd());
        if (co2 && event.getEvtVal() != null) {
            linkPreviousCo2(event, rules);
        }
        if (RiskCodeMapper.INFO.equals(event.getEvtTypeCd())) {
            event.setPrcsSttsCd(Codes.EVT_IGNORED);
            return null;
        }
        LocalDateTime at = event.getEvtOcrnDt();
        if (!co2) {
            int window = properties.getRisk().getRepeatWindowSec();
            event.setReptNmtm(normEventMapper.countRecentSame(event.getDvcMngNo(), event.getEvtTypeCd(),
                    at.minusSeconds(window), at) + 1);
        }
        int dedup = rules.defaults().dedupWindowSec();
        if (normEventMapper.countDuplicate(event.getDpcnId(), at.minusSeconds(dedup), at.plusSeconds(dedup)) > 0) {
            event.setPrcsSttsCd(Codes.EVT_DUPLICATE);
            return "중복키 " + event.getDpcnId();
        }
        EventScore score = scorer.score(event.toRiskEvent(), rules);
        event.apply(score);
        return score.reason();
    }

    private void linkPreviousCo2(NormEvent event, RuleSet rules) {
        LocalDateTime at = event.getEvtOcrnDt();
        NormEvent prev = normEventMapper.selectPrevCo2(event.getDvcMngNo(), at,
                at.minusMinutes(rules.defaults().co2MaxSampleGapMin()));
        if (prev != null && prev.getEvtVal() != null) {
            ZoneId zoneId = ZoneId.of("Asia/Seoul");
            event.setBfrDnstVal(prev.getEvtVal());
            event.setMsrmtElpsVal(BigDecimal.valueOf(Duration.between(prev.getEvtOcrnDt().atZone(zoneId), at.atZone(zoneId)).getSeconds()));
        }
    }

    private static String summary(NormEvent e, String note) {
        StringBuilder sb = new StringBuilder().append(e.getPrcsSttsCd());
        if (e.getEvtScr() != null) {
            sb.append(", 점수 ").append(e.getEvtScr()).append(" (기본 ").append(e.getBscScr()).append(" x 품질 ")
                    .append(e.getQltyCfc());
            if (e.getIflrtCrctScr() != null && e.getIflrtCrctScr() > 0) {
                sb.append(" + 추세 ").append(e.getIflrtCrctScr());
            }
            if (e.getReptCrctScr() != null && e.getReptCrctScr() > 0) {
                sb.append(" + 반복 ").append(e.getReptCrctScr());
            }
            sb.append(")");
        }
        if (e.getReptNmtm() != null && e.getReptNmtm() > 1) {
            sb.append(", 반복 ").append(e.getReptNmtm()).append("회");
        }
        if (note != null) {
            sb.append(", ").append(note);
        }
        return sb.toString();
    }
}
