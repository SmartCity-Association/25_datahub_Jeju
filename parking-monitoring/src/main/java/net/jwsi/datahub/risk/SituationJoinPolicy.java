package net.jwsi.datahub.risk;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Objects;

import org.springframework.stereotype.Component;

import net.jwsi.datahub.risk.RuleSet.Conditions;

@Component
public class SituationJoinPolicy {
    private static final int DEFAULT_WINDOW_SEC = 60;

    public record OpenSituation(String situationId, String parkingId, String zoneId, SituationCode code,
            String status, LocalDateTime firstEventAt, LocalDateTime lastEventAt) {
        public boolean closed() {
            return RiskCodes.RESOLVED.equals(status) || RiskCodes.CLOSED.equals(status);
        }
    }

    public boolean canJoin(OpenSituation s, RiskEvent e, RuleSet rules) {
        if (s.closed() || e.occurredAt() == null || e.zoneId() == null) {
            return false;
        }
        if (!Objects.equals(s.parkingId(), e.parkingId()) || !Objects.equals(s.zoneId(), e.zoneId())) {
            return false;
        }
        RuleSet.Defaults d = rules.defaults();
        int window = Math.max(windowSec(s.code(), rules), windowSec(e, rules)) + d.clockSkewToleranceSec();
        LocalDateTime earliest = s.firstEventAt().minusSeconds(d.lateArrivalReevaluateSec());
        LocalDateTime latest = s.lastEventAt().plusSeconds(window);
        return !e.occurredAt().isBefore(earliest) && !e.occurredAt().isAfter(latest);
    }

    public boolean isDuplicate(RiskEvent previous, RiskEvent next, RuleSet rules) {
        if (previous.dedupKey() == null || !previous.dedupKey().equals(next.dedupKey())) {
            return false;
        }
        if (previous.occurredAt() == null || next.occurredAt() == null) {
            return false;
        }
        ZoneId zoneId = ZoneId.of("Asia/Seoul");
        long gap = Math.abs(Duration.between(previous.occurredAt().atZone(zoneId), next.occurredAt().atZone(zoneId)).getSeconds());
        return gap <= rules.defaults().dedupWindowSec();
    }

    public int windowSec(SituationCode code, RuleSet rules) {
        if (code == SituationCode.EV_OCCUPANCY) {
            return rules.defaults().occupancyGraceMin() * 60;
        }
        return rules.windowSec(code.windowKey(), DEFAULT_WINDOW_SEC);
    }

    public int windowSec(RiskEvent e, RuleSet rules) {
        return rules.windowSec(windowKey(e, rules.conditions()), DEFAULT_WINDOW_SEC);
    }

    private String windowKey(RiskEvent e, Conditions c) {
        String type = e.eventType();
        if (e.isSource(RiskCodes.CO2)) {
            return "co2";
        }
        if (e.isSource(RiskCodes.EV_CHARGER) || c.in("VURIX_MONITORING", type) || c.in("NO_RESPONSE", type)) {
            return "deviceFault";
        }
        if (c.in("VURIX_FIRE", type) || c.in("SOUND_FIRE", type)) {
            return "fire";
        }
        if (c.in("VURIX_HUMAN", type) || c.in("SOUND_HUMAN", type)) {
            return "human";
        }
        if (c.in("VURIX_COLLISION", type) || c.in("SOUND_COLLISION", type)) {
            return "collision";
        }
        if (c.in("VURIX_SECURITY", type) || c.in("SOUND_SECURITY", type)) {
            return "security";
        }
        return null;
    }
}
