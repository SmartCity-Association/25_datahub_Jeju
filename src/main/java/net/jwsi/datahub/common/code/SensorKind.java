package net.jwsi.datahub.common.code;

import java.util.Set;

import net.jwsi.datahub.risk.RiskCodes;

public enum SensorKind {
    VIDEO("영상분석", RiskCodes.VURIX, Set.of("01", "03")),
    SOUND("음원분석", RiskCodes.SOUND, Set.of("02")),
    CO2("CO2감지", RiskCodes.CO2, Set.of("04"));

    private final String label;
    private final String sourceType;
    private final Set<String> deviceTypes;

    SensorKind(String label, String sourceType, Set<String> deviceTypes) {
        this.label = label;
        this.sourceType = sourceType;
        this.deviceTypes = deviceTypes;
    }

    public String label() {
        return label;
    }

    public String sourceType() {
        return sourceType;
    }

    public boolean acceptsDevice(String dvcTypeCd) {
        return deviceTypes.contains(dvcTypeCd);
    }
}
