package net.jwsi.datahub.situation.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.jwsi.datahub.common.lock.ZoneLocks;
import net.jwsi.datahub.config.DatahubProperties;
import net.jwsi.datahub.master.service.ParkingService;
import net.jwsi.datahub.master.vo.ParkingZone;
import net.jwsi.datahub.risk.RiskEvent;
import net.jwsi.datahub.risk.RiskGrade;
import net.jwsi.datahub.risk.RuleSet;
import net.jwsi.datahub.risk.SituationCode;
import net.jwsi.datahub.risk.SituationEvaluator.Assessment;
import net.jwsi.datahub.risk.SituationJoinPolicy;
import net.jwsi.datahub.risk.SituationJoinPolicy.OpenSituation;
import net.jwsi.datahub.situation.mapper.NormEventMapper;
import net.jwsi.datahub.situation.mapper.SituationMapper;
import net.jwsi.datahub.situation.vo.NormEvent;
import net.jwsi.datahub.situation.vo.Situation;

@Slf4j
@Service
@RequiredArgsConstructor
public class SituationService {
    private final NormEventService normEventService;
    private final SituationAssessor assessor;
    private final SituationWriter writer;
    private final RuleService ruleService;
    private final SituationJoinPolicy joinPolicy;
    private final SituationMapper situationMapper;
    private final NormEventMapper normEventMapper;
    private final ParkingService parkingService;
    private final DatahubProperties properties;
    private final TransactionTemplate tx;
    private final ZoneLocks zoneLocks;

    public void accept(NormEvent event) {
        zoneLocks.run(event.getZoneId(), () -> tx.execute(status -> {
            RuleSet rules = ruleService.forParking(event.getPrkMngId(), event.getEvtOcrnDt());
            if (normEventService.register(event, rules)) {
                place(event, rules);
            }
            return null;
        }));
    }

    private void place(NormEvent event, RuleSet rules) {
        ParkingZone zone = parkingService.findZone(event.getZoneId());
        RiskEvent riskEvent = event.toRiskEvent();
        for (Situation open : situationMapper.selectOpenSituations(event.getZoneId())) {
            if (open.getLastEvtDt() != null && joinPolicy.canJoin(toOpen(open), riskEvent, rules)
                    && merge(open, event, rules, zone, "상황 결합")) {
                return;
            }
        }

        Evaluation candidate = assessor.evaluate(candidates(event, riskEvent, rules), event, rules, zone);
        if (!candidate.found()) {
            log.info("상황 미생성 #{} - 결합 조건 없음 ({})", event.getEvtId(), event.getEvtTypeCd());
            return;
        }
        Assessment a = candidate.assessment();
        Situation holder = holdingIncident(event.getZoneId(), event.getEvtOcrnDt(), a.code());
        if (holder != null && merge(holder, event, rules, zone, "처리 중 사건에 결합")) {
            return;
        }
        if (a.grade() == RiskGrade.NORMAL) {
            log.info("상황 미생성 #{} - {} {}점 정상 등급", event.getEvtId(), a.code().label(), a.finalScore());
            return;
        }
        writer.save(null, event, candidate, rules, "상황 생성");
    }

    private List<NormEvent> candidates(NormEvent event, RiskEvent riskEvent, RuleSet rules) {
        int skew = rules.defaults().clockSkewToleranceSec();
        int lookback = joinPolicy.windowSec(riskEvent, rules) + skew;
        LocalDateTime at = event.getEvtOcrnDt();
        List<NormEvent> members = new ArrayList<>(normEventMapper.selectUnlinkedEvents(event.getZoneId(),
                at.minusSeconds(lookback), at.plusSeconds(skew), event.getEvtId()));
        members.add(event);
        return members;
    }

    private boolean merge(Situation target, NormEvent event, RuleSet rules, ParkingZone zone, String how) {
        List<NormEvent> members = new ArrayList<>(normEventMapper.selectBySituation(target.getSttnId()));
        members.removeIf(m -> Objects.equals(m.getEvtId(), event.getEvtId()));
        members.add(event);
        Evaluation ev = assessor.evaluate(members, event, rules, zone);
        if (!ev.links(event)) {
            return false;
        }
        boolean losesScore = target.getNowRiskGrdCd() != null && ev.assessment().grade() == null;
        SituationCode before = SituationCode.ofCode(target.getSttnCd());
        boolean otherUrgent = before != null && before.urgent() && !before.sameIncident(ev.assessment().code());
        if (losesScore || otherUrgent) {
            return false;
        }
        writer.save(target, event, ev, rules, how);
        return true;
    }

    private Situation holdingIncident(String zoneId, LocalDateTime at, SituationCode code) {
        LocalDateTime since = at.minusMinutes(properties.getRisk().getIncidentHoldMin());
        return situationMapper.selectHoldingSituations(zoneId, since).stream()
                .filter(s -> code.sameIncident(SituationCode.ofCode(s.getSttnCd()))).findFirst().orElse(null);
    }

    private static OpenSituation toOpen(Situation s) {
        return new OpenSituation(s.getSttnId(), s.getPrkMngId(), s.getZoneId(), SituationCode.ofCode(s.getSttnCd()),
                s.getSttnSttsCd(), s.getFrstOcrnDt(), s.getLastEvtDt());
    }
}
