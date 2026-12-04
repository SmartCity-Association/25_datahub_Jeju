package net.jwsi.datahub.incident.dto;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

import net.jwsi.datahub.common.code.Codes;
import net.jwsi.datahub.common.util.DateTimes;
import net.jwsi.datahub.incident.vo.FinalEvent;
import net.jwsi.datahub.incident.vo.ProcessHistory;
import net.jwsi.datahub.sop.vo.Sop;
import net.jwsi.datahub.sop.vo.SopChecklistItem;

public record IncidentTimeline(LocalDateTime detectedDt, LocalDateTime confirmedDt, LocalDateTime actedDt,
        LocalDateTime closedDt, Long toConfirmSec, Long toActionSec, Long toCloseSec, Long totalSec,
        String totalText) {

    public static IncidentTimeline of(FinalEvent event, List<ProcessHistory> history, Sop sop) {
        LocalDateTime detected = event.getOcrnDt();
        LocalDateTime confirmed = history.stream()
                .filter(h -> Codes.PRCS_IN_PROGRESS.equals(h.getChgPrcsSttsCd()))
                .map(ProcessHistory::getPrcsDt).findFirst().orElse(null);
        LocalDateTime acted = sop == null ? null : sop.getItems().stream()
                .filter(i -> "Y".equals(i.getFlfmtYn())).map(SopChecklistItem::getFlfmtDt)
                .filter(Objects::nonNull).max(LocalDateTime::compareTo).orElse(null);
        LocalDateTime closed = event.getCmptnDt();
        Long total = DateTimes.secondsBetween(detected, closed);
        return new IncidentTimeline(detected, confirmed, acted, closed, DateTimes.secondsBetween(detected, confirmed),
                DateTimes.secondsBetween(confirmed, acted),
                DateTimes.secondsBetween(acted != null ? acted : confirmed, closed), total,
                total == null ? "-" : format(total));
    }

    private static String format(long sec) {
        return sec >= 60 ? (sec / 60) + "분 " + (sec % 60) + "초" : sec + "초";
    }
}
