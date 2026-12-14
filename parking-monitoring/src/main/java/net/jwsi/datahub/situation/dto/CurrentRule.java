package net.jwsi.datahub.situation.dto;

import net.jwsi.datahub.situation.vo.RuleVersion;

public record CurrentRule(RuleVersion version, String fallbackVersion) {
}
