package net.jwsi.datahub.risk;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

final class RiskFixtures {
    static final LocalDateTime T0 = LocalDateTime.of(2026, 10, 19, 1, 0, 0);
    static final String PARKING = "PKLT-JJ-01";
    static final String ZONE = "ZONE-01";

    private static final AtomicInteger SEQ = new AtomicInteger();
    private static RuleSet rules;
    private static RuleSet rules12;

    private RiskFixtures() {
    }

    static RuleSet rules() {
        if (rules == null) {
            try (InputStream in = RiskFixtures.class.getResourceAsStream("/risk/rule-rb-1.1.json")) {
                rules = RuleSet.load("RB-1.1", in);
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        }
        return rules;
    }

    static RuleSet rules12() {
        if (rules12 == null) {
            try (InputStream in = RiskFixtures.class.getResourceAsStream("/risk/rule-rb-1.2.json")) {
                rules12 = RuleSet.load("RB-1.2", in);
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        }
        return rules12;
    }

    static RiskEvent.RiskEventBuilder event(String source, String type, LocalDateTime at) {
        return RiskEvent.builder().eventId("EVT-" + SEQ.incrementAndGet()).sourceType(source).eventType(type)
                .deviceId("DVC-" + source).parkingId(PARKING).zoneId(ZONE).occurredAt(at);
    }

    static RiskEvent vurix(String type, LocalDateTime at) {
        return event(RiskCodes.VURIX, type, at).build();
    }

    static RiskEvent sound(String type, String z, LocalDateTime at) {
        return event(RiskCodes.SOUND, type, at).similarity(z == null ? null : new BigDecimal(z)).build();
    }

    static RiskEvent co2(String ppm, String previous, int elapsedSec, LocalDateTime at) {
        return event(RiskCodes.CO2, "CO2_HIGH", at).value(new BigDecimal(ppm))
                .previousValue(previous == null ? null : new BigDecimal(previous))
                .elapsedSec(BigDecimal.valueOf(elapsedSec)).build();
    }

    static ChargerState charger(String status, boolean valid) {
        return new ChargerState("CSH-" + SEQ.incrementAndGet(), "CHGR-01", ZONE, status, valid, T0, null);
    }

    static ChargerState charger(String status, boolean valid, LocalDateTime lastChargeEnd) {
        return new ChargerState("CSH-" + SEQ.incrementAndGet(), "CHGR-01", ZONE, status, valid, T0, lastChargeEnd);
    }

    static EventScore score(RiskEvent e) {
        return new EventScorer().score(e, rules());
    }

    static SituationEvaluator.Context context(boolean chargingZone, List<ChargerState> chargers,
            RiskEvent... events) {
        List<EventScore> scores = Arrays.stream(events).map(RiskFixtures::score).toList();
        LocalDateTime at = Arrays.stream(events).map(RiskEvent::occurredAt).max(LocalDateTime::compareTo)
                .orElse(T0);
        return new SituationEvaluator.Context(PARKING, ZONE, chargingZone, scores, chargers, at);
    }
}
