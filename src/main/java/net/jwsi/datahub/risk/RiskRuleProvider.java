package net.jwsi.datahub.risk;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Component;

@Component
public class RiskRuleProvider {
    private final RuleSet current;
    private final String json;

    public RiskRuleProvider(ResourceLoader resourceLoader,
            @Value("${datahub.risk.rule-file:classpath:risk/rule-rb-1.2.json}") String location,
            @Value("${datahub.risk.default-rule-version:RB-1.2}") String version) {
        Resource resource = resourceLoader.getResource(location);
        if (resource == null || !resource.exists()) {
            throw new IllegalStateException("위험도 규칙 파일이 없습니다: " + location);
        }
        try (InputStream in = resource.getInputStream()) {
            this.json = new String(in.readAllBytes(), StandardCharsets.UTF_8);
            this.current = RuleSet.parse(version, json);
        } catch (IOException e) {
            throw new UncheckedIOException("위험도 규칙 파일을 읽을 수 없습니다: " + location, e);
        }
    }

    public RuleSet current() {
        return current;
    }

    public String json() {
        return json;
    }
}
