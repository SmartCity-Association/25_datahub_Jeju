package net.jwsi.datahub.incident.dto;

import java.util.List;

import net.jwsi.datahub.incident.vo.FinalEvent;
import net.jwsi.datahub.situation.vo.CalcHistory;

public record IncidentAnalysis(String summary, CalcHistory latestCalc, List<CalcHistory> calcHistory) {

    public static IncidentAnalysis of(FinalEvent event, List<CalcHistory> calcs) {
        CalcHistory latest = calcs.isEmpty() ? null : calcs.get(calcs.size() - 1);
        return new IncidentAnalysis(summarize(event, latest), latest, calcs);
    }

    private static String summarize(FinalEvent event, CalcHistory calc) {
        StringBuilder sb = new StringBuilder();
        sb.append(event.getZoneNm() != null ? event.getZoneNm() : event.getPkltNm()).append(" ")
                .append(event.getSttnNm());
        if (calc != null && calc.getResultScr() != null) {
            sb.append(", 위험도 ").append(calc.getResultScr()).append("점 (B ").append(calc.getBaseScr())
                    .append(" + X ").append(calc.getCrossScr()).append(" + C ").append(calc.getChargeScr()).append(")");
        }
        sb.append(" ").append(event.getRiskLvlNm()).append(" 단계");
        if (calc != null && calc.getCalcRsn() != null) {
            sb.append(". ").append(calc.getCalcRsn());
        }
        return sb.toString();
    }
}
