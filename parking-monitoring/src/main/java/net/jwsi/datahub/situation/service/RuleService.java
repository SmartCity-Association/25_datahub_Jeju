package net.jwsi.datahub.situation.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.jwsi.datahub.risk.RiskRuleProvider;
import net.jwsi.datahub.risk.RuleSet;
import net.jwsi.datahub.risk.SituationCode;
import net.jwsi.datahub.situation.dto.CurrentRule;
import net.jwsi.datahub.situation.mapper.RuleVersionMapper;
import net.jwsi.datahub.situation.vo.RiskRule;
import net.jwsi.datahub.situation.vo.RuleVersion;

@Slf4j
@Service
@RequiredArgsConstructor
public class RuleService {
    private final RuleVersionMapper ruleVersionMapper;
    private final RiskRuleProvider fallback;
    private final ObjectMapper objectMapper;
    private final Map<String, RuleSet> cache = new ConcurrentHashMap<>();

    public RuleSet forParking(String prkMngId, LocalDateTime at) {
        RuleVersion version = current(prkMngId, at);
        if (version == null) {
            return fallback.current();
        }
        RuleSet rules = cache.computeIfAbsent(version.getPkltId() + "|" + version.getRulVerId(), key -> {
            String json = ruleVersionMapper.selectRuleJson(version.getPkltId(), version.getRulVerId());
            if (json == null || json.isBlank()) {
                return null;
            }
            log.info("위험도 규칙 로드: {} {}", version.getPkltId(), version.getRulVerId());
            return RuleSet.parse(version.getRulVerId(), json);
        });
        return rules == null ? fallback.current() : rules;
    }

    public RuleVersion current(String prkMngId, LocalDateTime at) {
        if (prkMngId == null) {
            return null;
        }
        return ruleVersionMapper.selectRuleVersion(prkMngId, at == null ? LocalDateTime.now() : at);
    }

    public String fallbackVersion() {
        return fallback.current().version();
    }

    public CurrentRule currentRule(String prkMngId) {
        RuleVersion version = current(prkMngId, null);
        return new CurrentRule(version, version == null ? fallbackVersion() : null);
    }

    public List<RuleVersion> versions(String prkMngId) {
        return ruleVersionMapper.selectRuleVersions(prkMngId);
    }

    public List<RiskRule> rules(String prkMngId, String rulVerId) {
        String verId = rulVerId;
        String json;
        if (verId != null && !verId.isBlank()) {
            json = ruleVersionMapper.selectRuleJson(prkMngId, verId);
        } else {
            RuleVersion version = current(prkMngId, null);
            verId = version == null ? fallbackVersion() : version.getRulVerId();
            json = version == null ? fallback.json() : ruleVersionMapper.selectRuleJson(prkMngId, verId);
        }
        if (json == null || json.isBlank()) {
            return List.of();
        }
        try {
            JsonNode templates = objectMapper.readTree(json).path("ruleTemplates");
            List<RiskRule> rows = new ArrayList<>();
            int no = 0;
            for (JsonNode t : templates) {
                RiskRule r = new RiskRule();
                r.setPkltId(prkMngId);
                r.setRulVerId(verId);
                r.setRiskRulId(String.format("R-%03d", ++no));
                r.setRulClsfCd(text(t, "category"));
                r.setSouTypeCd(text(t, "sourceType"));
                r.setEvtTypeCd(text(t, "eventType"));
                String situation = text(t, "situationCode");
                SituationCode code = SituationCode.ofCode(situation);
                r.setSttnCd(code == null ? situation : code.code());
                r.setMinVl(decimal(t, "minValue"));
                r.setMaxVl(decimal(t, "maxValue"));
                r.setBscScr(integer(t, "baseScore"));
                r.setCrctScr(integer(t, "correctionScore"));
                r.setUplmtScr(integer(t, "upperLimit"));
                r.setLlmtScr(integer(t, "lowerLimit"));
                r.setRulParamJson(t.path("parameters").toString());
                r.setUseYn("Y");
                rows.add(r);
            }
            return rows;
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("위험도 규칙 JSON 해석 실패: " + verId, e);
        }
    }

    private static String text(JsonNode node, String field) {
        JsonNode v = node.path(field);
        return v.isMissingNode() || v.isNull() ? null : v.asText();
    }

    private static BigDecimal decimal(JsonNode node, String field) {
        JsonNode v = node.path(field);
        return v.isMissingNode() || v.isNull() ? null : v.decimalValue();
    }

    private static Integer integer(JsonNode node, String field) {
        JsonNode v = node.path(field);
        return v.isMissingNode() || v.isNull() ? null : v.asInt();
    }

    public void evict() {
        cache.clear();
    }
}
