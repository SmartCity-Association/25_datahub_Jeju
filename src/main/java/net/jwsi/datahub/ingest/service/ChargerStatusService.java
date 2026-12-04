package net.jwsi.datahub.ingest.service;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.jwsi.datahub.common.lock.ZoneLocks;
import net.jwsi.datahub.common.util.DateTimes;
import net.jwsi.datahub.common.util.JsonWriter;
import net.jwsi.datahub.master.dto.ChargerStatusUpdate;
import net.jwsi.datahub.master.service.ChargerService;
import net.jwsi.datahub.master.vo.Charger;
import net.jwsi.datahub.master.vo.ChargerStatusHistory;
import net.jwsi.datahub.risk.RiskCodeMapper;
import net.jwsi.datahub.risk.RiskCodes;
import net.jwsi.datahub.situation.service.RuleService;
import net.jwsi.datahub.situation.service.SituationService;
import net.jwsi.datahub.situation.vo.NormEvent;

@Slf4j
@Service
@RequiredArgsConstructor
public class ChargerStatusService {
    private static final String FAULT_CONDITION = "CHARGER_FAULT";

    private final ChargerService chargerService;
    private final SituationService situationService;
    private final RuleService ruleService;
    private final RiskCodeMapper codeMapper;
    private final JsonWriter jsonWriter;
    private final ZoneLocks zoneLocks;
    private final TransactionTemplate tx;

    public boolean apply(Charger current, ChargerStatusUpdate update, String source) {
        if (Objects.equals(current.getChgrSttsCd(), update.chgrSttsCd())
                && Objects.equals(current.getSttsUpdDt(), update.sttsUpdDt())) {
            return false;
        }
        zoneLocks.run(current.getZoneId(), () -> tx.execute(status -> {
            store(current, update, source);
            return null;
        }));
        return true;
    }

    private void store(Charger current, ChargerStatusUpdate update, String source) {
        ChargerStatusHistory history = chargerService.saveStatus(current.getChgrMngNo(), update);
        String before = codeMapper.chargerStatus(current.getChgrSttsCd());
        String after = codeMapper.chargerStatus(update.chgrSttsCd());
        log.info("충전기 상태 {} {} -> {} ({})", current.getChgrMngNo(), before, after, source);

        boolean changed = !Objects.equals(current.getChgrSttsCd(), update.chgrSttsCd());
        if (changed && update.sttsUpdDt() != null && ruleService.forParking(current.getPrkMngId(),
                update.sttsUpdDt()).conditions().in(FAULT_CONDITION, after)) {
            situationService.accept(faultEvent(current, history, after));
        }
    }

    private NormEvent faultEvent(Charger charger, ChargerStatusHistory history, String status) {
        NormEvent e = NormEvent.of(RiskCodes.EV_CHARGER, status, history.getSttsUpdDt());
        e.setSouEvtId(history.getChgrSttsNo());
        e.setChgrMngNo(charger.getChgrMngNo());
        e.setChgrSttsNo(history.getChgrSttsNo());
        e.locate(charger.getPrkMngId(), charger.getZoneId(), charger.getZoneNm());
        e.setRcptnDt(LocalDateTime.now());
        e.setQltySttsCd(RiskCodes.GOOD);
        e.setReptNmtm(1);
        e.setDpcnId(RiskCodes.EV_CHARGER + ":" + charger.getChgrMngNo() + ":" + status + ":"
                + history.getSttsUpdDt().format(DateTimes.COMPACT));
        Map<String, Object> raw = new LinkedHashMap<>();
        raw.put("chgrMngNo", charger.getChgrMngNo());
        raw.put("chgrSttsCd", history.getChgrSttsCd());
        raw.put("sttsUpdDt", String.valueOf(history.getSttsUpdDt()));
        e.setOrgnlEvtJson(jsonWriter.write(raw));
        return e;
    }
}
