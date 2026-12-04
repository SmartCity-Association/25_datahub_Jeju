package net.jwsi.datahub.risk;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.Predicate;
import java.util.stream.Collectors;

import org.springframework.stereotype.Component;

import net.jwsi.datahub.risk.RuleSet.Conditions;

@Component
public class SituationEvaluator {

    public record Context(String parkingId, String zoneId, boolean chargingZone, List<EventScore> events,
            List<ChargerState> chargers, LocalDateTime at) {
        public Context {
            events = events == null ? List.of() : List.copyOf(events);
            chargers = chargers == null ? List.of() : List.copyOf(chargers);
        }
    }

    public enum CalcStatus {
        COMPLETE, PENDING_SCORE_RULE
    }

    public enum Role {
        PRIMARY, SUPPORT
    }

    public record Evidence(EventScore score, Role role, boolean linked, String excludeReason) {
    }

    public record Assessment(SituationCode code, CalcStatus calcStatus, EventScore representative,
            List<Evidence> evidence, Integer baseScore, int crossScore, int chargeScore, Integer sum,
            Integer limited, Integer cap, Integer floor, Integer finalScore, RiskGrade grade, ChargerState charger,
            List<String> reasons, Map<String, Object> explanation) {
    }

    private record Facts(Context ctx, List<EventScore> active, ChargerState charging, ChargerState fault,
            ChargerState idle, Conditions cond) {
        boolean any(Predicate<EventScore> test) {
            return active.stream().anyMatch(test);
        }

        boolean vurix(EventScore s, String group) {
            return s.event().isSource(RiskCodes.VURIX) && cond.in(group, s.event().eventType());
        }

        boolean sound(EventScore s, String group, String zThreshold) {
            RiskEvent e = s.event();
            return e.isSource(RiskCodes.SOUND) && cond.in(group, e.eventType()) && e.similarity() != null
                    && e.similarity().compareTo(BigDecimal.ONE) <= 0
                    && e.similarity().compareTo(cond.threshold(zThreshold)) >= 0;
        }

        boolean co2(EventScore s, String valueThreshold, String riseThreshold) {
            RiskEvent e = s.event();
            if (!e.isSource(RiskCodes.CO2)) {
                return false;
            }
            boolean high = e.value() != null && e.value().compareTo(cond.threshold(valueThreshold)) >= 0;
            boolean rising = s.riseRate() != null && s.riseRate().compareTo(cond.threshold(riseThreshold)) >= 0;
            return high || rising;
        }

        boolean co2Level(EventScore s, String valueThreshold) {
            RiskEvent e = s.event();
            return e.isSource(RiskCodes.CO2) && e.value() != null
                    && e.value().compareTo(cond.threshold(valueThreshold)) >= 0;
        }

        boolean chargerFaultEvent(EventScore s) {
            return s.event().isSource(RiskCodes.EV_CHARGER) && cond.in("CHARGER_FAULT", s.event().eventType());
        }

        boolean noResponse(EventScore s) {
            return cond.in("NO_RESPONSE", s.event().eventType());
        }

        boolean otherCandidate(EventScore s) {
            if (s.event().isSource(RiskCodes.EV_CHARGER) || cond.in("INFORMATIONAL", s.event().eventType())
                    || cond.in("OTHER_EXCLUDED", s.event().eventType())) {
                return false;
            }
            if (s.status() == EventScore.Status.PENDING_SCORE_RULE) {
                return true;
            }
            return s.score() != null && s.score() >= cond.threshold("OTHER_MIN_SCORE").intValue();
        }

        boolean consecutiveRise() {
            BigDecimal min = cond.threshold("RISE_VENTILATION");
            Map<String, List<EventScore>> byDevice = active.stream().filter(s -> s.event().isSource(RiskCodes.CO2))
                    .collect(Collectors.groupingBy(s -> Objects.toString(s.event().deviceId(), "")));
            for (List<EventScore> series : byDevice.values()) {
                List<EventScore> ordered = series.stream()
                        .sorted(Comparator.comparing(s -> s.event().occurredAt())).toList();
                for (int i = 1; i < ordered.size(); i++) {
                    if (rising(ordered.get(i - 1), min) && rising(ordered.get(i), min)) {
                        return true;
                    }
                }
            }
            return false;
        }

        private static boolean rising(EventScore s, BigDecimal min) {
            return s.riseRate() != null && s.riseRate().compareTo(min) >= 0;
        }
    }

    public Optional<Assessment> evaluate(Context ctx, RuleSet rules) {
        Conditions cond = rules.conditions();
        LocalDateTime at = ctx.at() != null ? ctx.at()
                : ctx.events().stream().map(s -> s.event().occurredAt()).filter(Objects::nonNull)
                        .max(Comparator.naturalOrder()).orElse(null);
        List<EventScore> active = ctx.events().stream().filter(EventScore::usable).filter(s -> s.event().active())
                .toList();
        List<ChargerState> valid = ctx.chargers().stream().filter(ChargerState::valid).toList();
        ChargerState charging = valid.stream().filter(c -> cond.in("CHARGER_CHARGING", c.statusCode())).findFirst()
                .orElse(null);
        ChargerState fault = valid.stream().filter(c -> cond.in("CHARGER_FAULT", c.statusCode())).findFirst()
                .orElse(null);

        ZoneId zoneId = ZoneId.of("Asia/Seoul");
        ChargerState idle = valid.stream()
                .filter(c -> cond.in("CHARGER_IDLE", c.statusCode()))
                .filter(c -> c.lastChargeEndAt() != null && at != null
                        && Duration.between(c.lastChargeEndAt().atZone(zoneId), at.atZone(zoneId)).getSeconds()
                        > rules.defaults().occupancyGraceMin() * 60L)
                .findFirst()
                .orElse(null);
        Facts f = new Facts(ctx, active, charging, fault, idle, cond);

        SituationCode code = detect(f);
        if (code == null) {
            return Optional.empty();
        }
        List<EventScore> relevant = active.stream().filter(s -> relevant(code, s, f)).toList();
        return Optional.of(assess(code, relevant, f, rules));
    }

    private SituationCode detect(Facts f) {
        boolean vurixFire = f.any(s -> f.vurix(s, "VURIX_FIRE"));
        if (f.ctx().chargingZone() && vurixFire && f.charging() != null) {
            return SituationCode.EV_FIRE_RUNAWAY;
        }
        if (vurixFire || f.any(s -> f.sound(s, "SOUND_FIRE", "Z_HIGH"))) {
            return SituationCode.FIRE_GENERAL;
        }
        if ((f.ctx().chargingZone() || f.cond().flag("COLLISION_ANY_ZONE")) && f.any(s -> f.vurix(s, "VURIX_COLLISION")
                || f.sound(s, "SOUND_COLLISION", "Z_HIGH"))) {
            return SituationCode.EV_CHARGER_COLLISION;
        }
        if (f.any(s -> f.vurix(s, "VURIX_HUMAN") || f.sound(s, "SOUND_HUMAN", "Z_HIGH"))) {
            return SituationCode.HUMAN_EMERGENCY;
        }
        if (f.any(s -> f.vurix(s, "VURIX_SECURITY") || f.sound(s, "SOUND_SECURITY", "Z_HIGH"))) {
            return SituationCode.SECURITY_DAMAGE;
        }
        if (f.any(s -> f.co2Level(s, "CO2_VENTILATION")) || f.consecutiveRise()) {
            return SituationCode.VENTILATION;
        }
        if (f.any(f::chargerFaultEvent)) {
            return SituationCode.EV_CHARGER_FAULT;
        }
        if (f.any(s -> f.vurix(s, "VURIX_MONITORING") || f.noResponse(s))) {
            return SituationCode.MONITORING_GAP;
        }
        if (f.idle() != null && f.any(s -> f.vurix(s, "VURIX_OCCUPANCY"))) {
            return SituationCode.EV_OCCUPANCY;
        }
        if (f.any(f::otherCandidate)) {
            return SituationCode.OTHER;
        }
        return null;
    }

    private boolean relevant(SituationCode code, EventScore s, Facts f) {
        return switch (code) {
            case EV_FIRE_RUNAWAY -> f.vurix(s, "VURIX_FIRE") || f.sound(s, "SOUND_FIRE", "Z_SUPPORT")
                    || f.co2(s, "CO2_HIGH", "RISE_HIGH");
            case FIRE_GENERAL -> f.vurix(s, "VURIX_FIRE") || f.sound(s, "SOUND_FIRE", "Z_HIGH")
                    || f.co2(s, "CO2_HIGH", "RISE_HIGH");
            case EV_CHARGER_COLLISION -> f.vurix(s, "VURIX_COLLISION") || f.sound(s, "SOUND_COLLISION", "Z_HIGH");
            case HUMAN_EMERGENCY -> f.vurix(s, "VURIX_HUMAN") || f.sound(s, "SOUND_HUMAN", "Z_HIGH")
                    || f.sound(s, "SOUND_HUMAN_SUPPORT", "Z_SUPPORT");
            case SECURITY_DAMAGE -> f.vurix(s, "VURIX_SECURITY") || f.sound(s, "SOUND_SECURITY", "Z_HIGH")
                    || (f.vurix(s, "VURIX_MOTION") && f.any(x -> x.event().isSource(RiskCodes.SOUND)
                            && f.cond().in("SOUND_SECURITY", x.event().eventType())));
            case VENTILATION -> f.co2(s, "CO2_VENTILATION", "RISE_VENTILATION") || f.vurix(s, "VURIX_CONGESTION");
            case EV_CHARGER_FAULT -> f.chargerFaultEvent(s);
            case MONITORING_GAP -> f.vurix(s, "VURIX_MONITORING") || f.noResponse(s);
            case EV_OCCUPANCY -> f.vurix(s, "VURIX_OCCUPANCY");
            case OTHER -> f.otherCandidate(s);
        };
    }

    private Assessment assess(SituationCode code, List<EventScore> relevant, Facts f, RuleSet rules) {
        Conditions cond = f.cond();
        List<String> reasons = new ArrayList<>();
        Integer b = relevant.stream().filter(EventScore::scored).map(EventScore::score).max(Integer::compare)
                .orElse(null);

        Set<String> sources = relevant.stream().map(s -> s.event().sourceType())
                .filter(RiskCodes.INDEPENDENT_SOURCES::contains).collect(Collectors.toCollection(TreeSet::new));
        int x = sources.isEmpty() ? 0 : RuleSet.lookup(rules.crossSource(), BigDecimal.valueOf(sources.size()), 0);
        int c = code.chargingSensitive() && f.charging() != null ? rules.chargeContextBonus() : 0;

        if (code == SituationCode.FIRE_GENERAL && f.ctx().chargingZone() && f.charging() == null
                && f.any(s -> f.vurix(s, "VURIX_FIRE"))) {
            reasons.add("충전 중 상태가 유효하지 않아 일반 화재로 판정");
        }

        Integer cap = rules.caps().get(code.name());
        if (rules.lowSimilarityCap() != null && lowSimilaritySoundOnly(relevant, cond)) {
            cap = cap == null ? rules.lowSimilarityCap() : Math.min(cap, rules.lowSimilarityCap());
        }
        boolean singleSource = rules.singleSourceCap() != null && sources.size() <= 1
                && rules.singleSourceSituations().contains(code.name());
        if (singleSource) {
            cap = cap == null ? rules.singleSourceCap() : Math.min(cap, rules.singleSourceCap());
        }
        Integer floor = relevant.stream().filter(EventScore::scored)
                .flatMap(s -> rules.floors().stream().filter(fl -> fl.matches(s)))
                .map(RuleSet.Floor::score).max(Integer::compare).orElse(null);

        Integer sum = null;
        Integer limited = null;
        Integer finalScore = null;
        RiskGrade grade = null;
        CalcStatus status;
        if (b == null) {
            status = CalcStatus.PENDING_SCORE_RULE;
            floor = null;
            reasons.add("점수 규칙 대기");
        } else {
            status = CalcStatus.COMPLETE;
            sum = b + x + c;
            limited = EventScorer.clamp(sum);
            int value = limited;
            if (cap != null && value > cap) {
                value = cap;
                reasons.add((singleSource ? "단일 원천 상한 " : "상황 상한 ") + cap + " 적용");
            }
            if (floor != null && value < floor) {
                value = floor;
                reasons.add("안전 하한 " + floor + " 적용");
            }
            finalScore = value;
            grade = RuleSet.lookup(rules.grades(), BigDecimal.valueOf(value));
            if (x > 0) {
                reasons.add("독립 원천 " + sources.size() + "종 교차검증 +" + x);
            }
            if (c > 0) {
                reasons.add("동일 구역 충전 중 +" + c);
            }
        }

        EventScore representative = relevant.stream().filter(EventScore::scored)
                .max(Comparator.comparing(EventScore::score)
                        .thenComparing(s -> s.event().occurredAt(), Comparator.reverseOrder()))
                .orElse(relevant.stream().min(Comparator.comparing(s -> s.event().occurredAt())).orElse(null));

        List<Evidence> evidence = new ArrayList<>();
        for (EventScore s : f.ctx().events()) {
            if (!s.usable()) {
                evidence.add(new Evidence(s, Role.SUPPORT, false, s.reason()));
            } else if (!s.event().active()) {
                evidence.add(new Evidence(s, Role.SUPPORT, false, "해제된 이벤트"));
            } else if (relevant.contains(s)) {
                evidence.add(new Evidence(s, s == representative ? Role.PRIMARY : Role.SUPPORT, true, null));
            } else {
                evidence.add(new Evidence(s, Role.SUPPORT, false, "상황 조건과 관련 없음"));
            }
        }

        ChargerState charger = switch (code) {
            case EV_CHARGER_FAULT -> f.fault();
            case EV_OCCUPANCY -> f.idle();
            default -> c > 0 || code == SituationCode.EV_FIRE_RUNAWAY ? f.charging() : null;
        };

        Map<String, Object> explanation = new LinkedHashMap<>();
        explanation.put("situation", code.name());
        explanation.put("events", relevant.stream().map(s -> s.event().eventId()).toList());
        explanation.put("sources", List.copyOf(sources));
        explanation.put("B", b);
        explanation.put("X", x);
        explanation.put("C", c);
        explanation.put("sum", sum);
        explanation.put("clamp", limited);
        explanation.put("cap", cap);
        explanation.put("floor", floor);
        explanation.put("final", finalScore);
        explanation.put("grade", grade == null ? null : grade.name());
        explanation.put("chargingZone", f.ctx().chargingZone());
        explanation.put("chargerStatusId", charger == null ? null : charger.statusId());
        explanation.put("ruleVersion", rules.version());

        return new Assessment(code, status, representative, List.copyOf(evidence), b, x, c, sum, limited, cap, floor,
                finalScore, grade, charger, List.copyOf(reasons), explanation);
    }

    private boolean lowSimilaritySoundOnly(List<EventScore> relevant, Conditions cond) {
        if (relevant.isEmpty() || !relevant.stream().allMatch(s -> s.event().isSource(RiskCodes.SOUND))) {
            return false;
        }
        BigDecimal limit = cond.threshold("Z_LOW_SIMILARITY");
        return relevant.stream().allMatch(s -> s.event().similarity() != null
                && s.event().similarity().compareTo(limit) < 0);
    }
}
