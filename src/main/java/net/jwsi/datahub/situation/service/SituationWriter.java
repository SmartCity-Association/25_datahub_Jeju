package net.jwsi.datahub.situation.service;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.jwsi.datahub.common.api.ApiException;
import net.jwsi.datahub.common.code.Codes;
import net.jwsi.datahub.common.util.Ids;
import net.jwsi.datahub.common.util.JsonWriter;
import net.jwsi.datahub.common.util.Texts;
import net.jwsi.datahub.config.DatahubProperties;
import net.jwsi.datahub.incident.service.IncidentSyncService;
import net.jwsi.datahub.risk.RiskGrade;
import net.jwsi.datahub.risk.RuleSet;
import net.jwsi.datahub.risk.SituationCode;
import net.jwsi.datahub.risk.SituationEvaluator.Assessment;
import net.jwsi.datahub.risk.SituationEvaluator.Evidence;
import net.jwsi.datahub.situation.mapper.RiskCalcMapper;
import net.jwsi.datahub.situation.mapper.SituationMapper;
import net.jwsi.datahub.situation.vo.CalcHistory;
import net.jwsi.datahub.situation.vo.NormEvent;
import net.jwsi.datahub.situation.vo.Situation;

@Slf4j
@Component
@RequiredArgsConstructor
class SituationWriter {
    private final SituationMapper situationMapper;
    private final RiskCalcMapper riskCalcMapper;
    private final ResponseActionService responseActionService;
    private final IncidentSyncService incidentSyncService;
    private final DatahubProperties properties;
    private final JsonWriter jsonWriter;

    void save(Situation existing, NormEvent trigger, Evaluation ev, RuleSet rules, String how) {
        Assessment a = ev.assessment();
        boolean join = existing != null;
        LocalDateTime now = LocalDateTime.now();
        RiskGrade previous = join ? RiskGrade.ofCode(existing.getNowRiskGrdCd()) : null;
        String previousCode = join ? existing.getSttnCd() : null;
        List<NormEvent> linked = ev.linked();
        LocalDateTime firstLinked = linked.stream().map(NormEvent::getEvtOcrnDt).filter(Objects::nonNull)
                .min(Comparator.naturalOrder()).orElse(null);

        Situation s;
        SituationCode code = a.code();
        if (join) {
            s = existing;
            if (!Codes.STTN_ACKNOWLEDGED.equals(s.getSttnSttsCd())) {
                s.setSttnSttsCd(Codes.STTN_UPDATED);
            }
            if (firstLinked != null) {
                s.setFrstOcrnDt(firstLinked);
            }
            code = keepHigherPriority(SituationCode.ofCode(existing.getSttnCd()), code);
        } else {
            s = open(trigger, firstLinked != null ? firstLinked : trigger.getEvtOcrnDt());
        }
        NormEvent representative = ev.representative();
        s.setSttnCd(code.code());
        s.setRprsEvtId(representative != null ? representative.getEvtId() : trigger.getEvtId());
        s.setLastMdfcnDt(now);
        s.setNowRiskScr(a.finalScore());
        s.setNowRiskGrdCd(a.grade() == null ? null : a.grade().name());
        s.setRulVerId(rules.version());
        s.setCalcSttsCd(a.calcStatus().name());
        if (a.charger() != null) {
            s.setChgrMngNo(a.charger().chargerId());
        }
        if (!join) {
            situationMapper.insertSituation(s);
        } else if (situationMapper.updateSituation(s) == 0) {
            throw new ApiException(HttpStatus.CONFLICT, "이미 종료된 현장상황입니다: " + s.getSttnId());
        }

        LocalDateTime repAt = representative != null ? representative.getEvtOcrnDt() : trigger.getEvtOcrnDt();
        saveMembers(s, trigger, ev, join, repAt);
        saveCalc(s, a, rules, now);

        RiskGrade grade = a.grade();
        boolean escalated = grade != null && (previous == null || grade.ordinal() > previous.ordinal());
        if (escalated && grade.atLeast(RiskGrade.WATCH)) {
            responseActionService.request(s.getSttnId(), grade, now);
        }
        logResult(s, how, code, previousCode, linked, a);

        if (grade != null && grade.atLeast(incidentMinGrade())) {
            incidentSyncService.syncFromSituation(s, linked, grade);
        }
    }

    private static Situation open(NormEvent trigger, LocalDateTime firstAt) {
        Situation s = new Situation();
        s.setSttnId(Ids.next("STTN"));
        s.setZoneId(trigger.getZoneId());
        s.setZoneNm(trigger.getZoneNm());
        s.setPrkMngId(trigger.getPrkMngId());
        s.setSttnSttsCd(Codes.STTN_OPEN);
        s.setFrstOcrnDt(firstAt);
        return s;
    }

    private static SituationCode keepHigherPriority(SituationCode before, SituationCode after) {
        return before != null && before.sameIncident(after) && before.priority() < after.priority() ? before : after;
    }

    private void saveMembers(Situation s, NormEvent trigger, Evaluation ev, boolean join, LocalDateTime repAt) {
        ZoneId zoneId = ZoneId.of("Asia/Seoul");

        for (Evidence e : ev.assessment().evidence()) {
            NormEvent m = ev.member(e);
            if (m == null || !(join || e.linked() || m == trigger)) {
                continue;
            }

            BigDecimal diff = m.getEvtOcrnDt() == null || repAt == null ? null : BigDecimal.valueOf(Duration.between(repAt.atZone(zoneId), m.getEvtOcrnDt().atZone(zoneId)).toMillis(), 3);

            String linkYn = e.linked() ? "Y" : "N";
            String exclRsn = Texts.truncate(e.excludeReason(), 300);
            if (situationMapper.updateSituationEventRole(s.getSttnId(), m.getEvtId(), e.role().name(), linkYn, diff,
                    exclRsn) == 0) {
                situationMapper.insertSituationEvent(s.getSttnId() + "-" + m.getEvtId(), s.getSttnId(),
                        m.getEvtId(), e.role().name(), linkYn, diff, exclRsn);
            }
        }
    }

    private void saveCalc(Situation s, Assessment a, RuleSet rules, LocalDateTime now) {
        CalcHistory calc = new CalcHistory();
        calc.setRiskCalcId(Ids.next("RC"));
        calc.setSttnId(s.getSttnId());
        calc.setZoneId(s.getZoneId());
        calc.setRulVerId(rules.version());
        calc.setRprsEvtId(s.getRprsEvtId());
        calc.setBaseScr(a.baseScore());
        calc.setCrossScr(a.crossScore());
        calc.setChargeScr(a.chargeScore());
        calc.setSumScr(a.sum());
        calc.setLimitScr(a.limited());
        calc.setUpperScr(a.cap());
        calc.setLowerScr(a.floor());
        calc.setResultScr(a.finalScore());
        calc.setRiskGrdCd(s.getNowRiskGrdCd());
        calc.setCalcSttsCd(a.calcStatus().name());
        calc.setCalcRsn(Texts.truncate(String.join(", ", a.reasons()), 500));
        calc.setCalcExplnJson(jsonWriter.write(a.explanation()));
        calc.setCalcDt(now);
        riskCalcMapper.insertCalc(calc);
    }

    private void logResult(Situation s, String how, SituationCode code, String previousCode, List<NormEvent> linked,
            Assessment a) {
        String change = previousCode != null && !previousCode.equals(s.getSttnCd())
                ? " (상황 변경 " + SituationCode.labelOf(previousCode) + "->" + code.label() + ")"
                : "";
        log.info("{} #{} {}, 연결 이벤트 {}건{}", how, s.getSttnId(), code.label(), linked.size(), change);
        RiskGrade grade = a.grade();
        log.info("위험도 #{} {}{} - B {} + X {} + C {}{}", s.getSttnId(),
                a.finalScore() == null ? "대기" : a.finalScore() + "점", grade == null ? "" : " " + grade.label(),
                a.baseScore(), a.crossScore(), a.chargeScore(), a.reasons().isEmpty() ? "" : " / " + String.join(", ", a.reasons()));
    }

    private RiskGrade incidentMinGrade() {
        RiskGrade min = RiskGrade.ofCode(properties.getRisk().getIncidentMinGrade());
        return min == null ? RiskGrade.CAUTION : min;
    }
}
