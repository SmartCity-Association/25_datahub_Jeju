package net.jwsi.datahub.risk;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

@Component
public class RiskCodeMapper {
    public static final String INFO = "INFO";
    public static final String UNKNOWN = "UNKNOWN";

    private final Map<String, Map<String, String>> maps = new HashMap<>();

    public RiskCodeMapper(ResourceLoader resourceLoader,
            @Value("${datahub.risk.code-map:classpath:risk/code-map.json}") String location) {
        Resource resource = resourceLoader.getResource(location);
        if (resource == null || !resource.exists()) {
            throw new IllegalStateException("코드 매핑 파일이 없습니다: " + location);
        }
        try (InputStream in = resource.getInputStream()) {
            JsonNode root = new ObjectMapper().readTree(in);
            root.properties().forEach(group -> {
                Map<String, String> map = new HashMap<>();
                group.getValue().properties().forEach(e -> map.put(e.getKey(), e.getValue().asText()));
                maps.put(group.getKey(), Map.copyOf(map));
            });
        } catch (IOException e) {
            throw new UncheckedIOException("코드 매핑 파일을 읽을 수 없습니다: " + location, e);
        }
    }

    public String eventType(String sourceType, String rawCode) {
        if (sourceType == null || rawCode == null) {
            return INFO;
        }
        String mapped = maps.getOrDefault(sourceType, Map.of()).get(rawCode);
        return mapped == null ? INFO : mapped;
    }

    public String chargerStatus(String rawCode) {
        if (rawCode == null) {
            return UNKNOWN;
        }
        String mapped = maps.getOrDefault("CHARGER", Map.of()).get(rawCode);
        return mapped == null ? UNKNOWN : mapped;
    }
}
