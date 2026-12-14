package net.jwsi.datahub.risk;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

public record RuleSet(String version, Map<String, Integer> baseScores, List<Band<Integer>> co2Bands,
        Map<String, BigDecimal> qualityFactors, List<Band<BigDecimal>> similarityFactors,
        List<Band<Integer>> trendBonus, List<Band<Integer>> repeatBonus, List<Band<Integer>> crossSource,
        int chargeContextBonus, Map<String, Integer> caps, Integer lowSimilarityCap, Integer singleSourceCap,
        Set<String> singleSourceSituations, List<Floor> floors,
        List<Band<RiskGrade>> grades, Map<String, Integer> windowsSec, Defaults defaults, Conditions conditions) {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    public record Band<T>(BigDecimal min, T value) {
    }

    public record Floor(String sourceType, String eventType, BigDecimal minSimilarity, int score) {
        public boolean matches(EventScore score) {
            RiskEvent e = score.event();
            if (!sourceType.equals(e.sourceType()) || !eventType.equals(e.eventType()) || !e.active()) {
                return false;
            }
            return minSimilarity == null || (e.similarity() != null && e.similarity().compareTo(BigDecimal.ONE) <= 0
                    && e.similarity().compareTo(minSimilarity) >= 0);
        }
    }

    public record Defaults(int clockSkewToleranceSec, int dedupWindowSec, int lateArrivalReevaluateSec,
            int co2MaxSampleGapMin, int occupancyGraceMin) {
    }

    public record Conditions(Map<String, Set<String>> groups, Map<String, BigDecimal> thresholds, Set<String> flags) {
        public boolean flag(String name) {
            return flags.contains(name);
        }

        public boolean in(String group, String type) {
            return type != null && groups.getOrDefault(group, Set.of()).contains(type);
        }

        public BigDecimal threshold(String name) {
            BigDecimal value = thresholds.get(name);
            if (value == null) {
                throw new IllegalStateException("위험도 조건 임계값 없음: " + name);
            }
            return value;
        }

        static Conditions defaults() {
            Map<String, Set<String>> groups = new LinkedHashMap<>();
            groups.put("VURIX_FIRE", Set.of("FIRE", "SMOKE"));
            groups.put("VURIX_COLLISION", Set.of("VEHICLE_ACCIDENT", "CHARGER_COLLISION"));
            groups.put("VURIX_HUMAN", Set.of("FALL", "VIOLENCE"));
            groups.put("VURIX_SECURITY", Set.of("INTRUSION", "FENCE_INTRUSION", "THEFT", "CAMERA_DAMAGE"));
            groups.put("VURIX_MONITORING", Set.of("BLACKOUT", "CAMERA_DISCONNECTED"));
            groups.put("VURIX_OCCUPANCY", Set.of("PARKING", "LONG_STOP", "LONG_OCCUPANCY"));
            groups.put("VURIX_CONGESTION", Set.of("CONGESTION"));
            groups.put("VURIX_MOTION", Set.of("MOTION"));
            groups.put("SOUND_FIRE", Set.of("EXPLOSION"));
            groups.put("SOUND_COLLISION", Set.of("VEHICLE_COLLISION"));
            groups.put("SOUND_HUMAN", Set.of("SCREAM", "STRUCTURED_CALL"));
            groups.put("SOUND_HUMAN_SUPPORT", Set.of("SUDDEN_BRAKE", "VEHICLE_COLLISION"));
            groups.put("SOUND_SECURITY", Set.of("GLASS_BREAK"));
            groups.put("CHARGER_CHARGING", Set.of("CHARGING"));
            groups.put("CHARGER_FAULT", Set.of("COMM_LOSS", "STOPPED", "INSPECTION"));
            groups.put("CHARGER_IDLE", Set.of("AVAILABLE", "COMPLETE"));
            groups.put("NO_RESPONSE", Set.of("NO_RESPONSE"));
            groups.put("INFORMATIONAL", Set.of("INFO", "KEEP_ALIVE"));
            groups.put("OTHER_EXCLUDED", Set.of());

            Map<String, BigDecimal> thresholds = new LinkedHashMap<>();
            thresholds.put("Z_HIGH", new BigDecimal("0.85"));
            thresholds.put("Z_SUPPORT", new BigDecimal("0.70"));
            thresholds.put("Z_LOW_SIMILARITY", new BigDecimal("0.50"));
            thresholds.put("CO2_VENTILATION", new BigDecimal("1500"));
            thresholds.put("CO2_HIGH", new BigDecimal("2000"));
            thresholds.put("RISE_VENTILATION", new BigDecimal("30"));
            thresholds.put("RISE_HIGH", new BigDecimal("60"));
            thresholds.put("OTHER_MIN_SCORE", new BigDecimal("40"));
            return new Conditions(groups, thresholds, Set.of());
        }

        Conditions merge(JsonNode node) {
            if (node == null || node.isMissingNode() || node.isNull()) {
                return this;
            }
            Map<String, Set<String>> mergedGroups = new LinkedHashMap<>(groups);
            node.path("groups").properties().forEach(entry -> {
                Set<String> values = new LinkedHashSet<>();
                entry.getValue().forEach(v -> values.add(v.asText()));
                mergedGroups.put(entry.getKey(), Set.copyOf(values));
            });
            Map<String, BigDecimal> mergedThresholds = new LinkedHashMap<>(thresholds);
            node.path("thresholds").properties()
                    .forEach(entry -> mergedThresholds.put(entry.getKey(), entry.getValue().decimalValue()));
            Set<String> mergedFlags = flags;
            if (node.has("flags")) {
                Set<String> values = new LinkedHashSet<>();
                node.path("flags").forEach(v -> values.add(v.asText()));
                mergedFlags = Set.copyOf(values);
            }
            return new Conditions(Map.copyOf(mergedGroups), Map.copyOf(mergedThresholds), mergedFlags);
        }
    }

    public Integer baseScore(String sourceType, String eventType) {
        return baseScores.get(sourceType + ":" + eventType);
    }

    public int windowSec(String key, int fallback) {
        return key == null ? fallback : windowsSec.getOrDefault(key, fallback);
    }

    public static <T> T lookup(List<Band<T>> bands, BigDecimal value) {
        if (value == null) {
            return null;
        }
        T found = null;
        for (Band<T> band : bands) {
            if (band.min() == null || band.min().compareTo(value) <= 0) {
                found = band.value();
            }
        }
        return found;
    }

    public static <T> T lookup(List<Band<T>> bands, BigDecimal value, T fallback) {
        T found = lookup(bands, value);
        return found == null ? fallback : found;
    }

    public static RuleSet load(String version, InputStream in) {
        try {
            return parse(version, MAPPER.readTree(in));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public static RuleSet parse(String version, String json) {
        try {
            return parse(version, MAPPER.readTree(json));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public static RuleSet parse(String version, JsonNode root) {
        Map<String, Integer> baseScores = new HashMap<>();
        List<Band<Integer>> co2 = new ArrayList<>();
        Map<String, BigDecimal> quality = new HashMap<>();
        List<Band<BigDecimal>> similarity = new ArrayList<>();
        List<Band<Integer>> trend = new ArrayList<>();
        List<Band<Integer>> repeat = new ArrayList<>();
        List<Band<Integer>> cross = new ArrayList<>();
        Map<String, Integer> caps = new HashMap<>();
        List<Floor> floors = new ArrayList<>();
        List<Band<RiskGrade>> grades = new ArrayList<>();
        int chargeBonus = 0;
        Integer lowSimilarityCap = null;
        Integer singleSourceCap = null;
        Set<String> singleSourceSituations = new LinkedHashSet<>();

        for (JsonNode t : root.path("ruleTemplates")) {
            String category = t.path("category").asText();
            String source = text(t, "sourceType");
            String type = text(t, "eventType");
            BigDecimal min = decimal(t, "minValue");
            JsonNode params = t.path("parameters");
            switch (category) {
                case "EVENT_BASE" -> baseScores.put(source + ":" + type, t.path("baseScore").asInt());
                case "CO2_BASE" -> co2.add(new Band<>(min, t.path("baseScore").asInt()));
                case "GENERAL_QUALITY" -> quality.put(qualityKey(params.path("condition").asText()),
                        params.path("factor").decimalValue());
                case "SOUND_Z_FACTOR" -> similarity.add(new Band<>(min, params.path("factor").decimalValue()));
                case "CO2_TREND" -> trend.add(new Band<>(min, t.path("correctionScore").asInt()));
                case "REPEAT_BONUS" -> repeat.add(new Band<>(min, t.path("correctionScore").asInt()));
                case "CROSS_SOURCE" -> cross.add(new Band<>(min, t.path("correctionScore").asInt()));
                case "CHARGER_CONTEXT" -> chargeBonus = t.path("correctionScore").asInt();
                case "SITUATION_CAP" -> {
                    if ("LOW_SIMILARITY_SINGLE".equals(type)) {
                        lowSimilarityCap = t.path("upperLimit").asInt();
                    } else {
                        caps.put(text(t, "situationCode"), t.path("upperLimit").asInt());
                    }
                }
                case "SINGLE_SOURCE_CAP" -> {
                    singleSourceCap = t.path("upperLimit").asInt();
                    params.path("situations").forEach(v -> singleSourceSituations.add(v.asText()));
                }
                case "SAFETY_FLOOR" -> floors.add(new Floor(source, type, min, t.path("lowerLimit").asInt()));
                case "RISK_GRADE" -> grades.add(new Band<>(min, RiskGrade.valueOf(params.path("grade").asText())));
                default -> {
                }
            }
        }

        Map<String, Integer> windows = new HashMap<>();
        root.path("eventWindowsSec").properties().forEach(e -> windows.put(e.getKey(), e.getValue().asInt()));
        JsonNode d = root.path("operationalDefaults");
        Defaults defaults = new Defaults(d.path("clockSkewToleranceSec").asInt(5), d.path("dedupWindowSec").asInt(3),
                d.path("lateArrivalReevaluateSec").asInt(300), d.path("co2MaxSampleGapMin").asInt(10),
                d.path("occupancyGraceMin").asInt(30));
        Conditions conditions = Conditions.defaults().merge(root.path("situationConditions"));

        return new RuleSet(version, Map.copyOf(baseScores), sorted(co2), Map.copyOf(quality), sorted(similarity),
                sorted(trend), sorted(repeat), sorted(cross), chargeBonus, Map.copyOf(caps), lowSimilarityCap,
                singleSourceCap, Set.copyOf(singleSourceSituations), List.copyOf(floors), sorted(grades), Map.copyOf(windows), defaults, conditions);
    }

    private static <T> List<Band<T>> sorted(List<Band<T>> bands) {
        List<Band<T>> copy = new ArrayList<>(bands);
        copy.sort(Comparator.comparing(Band::min, Comparator.nullsFirst(Comparator.naturalOrder())));
        return List.copyOf(copy);
    }

    private static String qualityKey(String condition) {
        return "VALID".equals(condition) ? RiskCodes.GOOD : condition;
    }

    private static String text(JsonNode node, String field) {
        JsonNode value = node.path(field);
        return value.isMissingNode() || value.isNull() ? null : value.asText();
    }

    private static BigDecimal decimal(JsonNode node, String field) {
        JsonNode value = node.path(field);
        return value.isMissingNode() || value.isNull() ? null : value.decimalValue();
    }
}
