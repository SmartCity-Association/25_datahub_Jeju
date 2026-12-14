package net.jwsi.datahub.master.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import net.jwsi.datahub.common.api.ApiException;
import net.jwsi.datahub.common.code.Codes;
import net.jwsi.datahub.config.DatahubProperties;
import net.jwsi.datahub.master.dto.ChargerInfoUpdate;
import net.jwsi.datahub.master.dto.ChargerStatusUpdate;
import net.jwsi.datahub.master.mapper.ChargerMapper;
import net.jwsi.datahub.master.vo.Charger;
import net.jwsi.datahub.master.vo.ChargerStatusHistory;

@Service
@RequiredArgsConstructor
public class ChargerService {
    private final ChargerMapper chargerMapper;
    private final DatahubProperties properties;

    public List<Charger> list(String prkMngId, String zoneId, String chgrSttsCd, String chgrMngNo, String chrstnNm) {
        return chargerMapper.selectChargerList(prkMngId, zoneId, chgrSttsCd, chgrMngNo, chrstnNm);
    }

    public List<Charger> all() {
        return list(null, null, null, null, null);
    }

    public List<Charger> inParking(String prkMngId) {
        return list(prkMngId, null, null, null, null);
    }

    public List<Charger> inZone(String zoneId) {
        return list(null, zoneId, null, null, null);
    }

    public List<Charger> abnormalInZone(String zoneId) {
        return inZone(zoneId).stream().filter(c -> Codes.isChargerAbnormal(c.getChgrSttsCd())).toList();
    }

    public long countAbnormal() {
        return all().stream().filter(c -> Codes.isChargerAbnormal(c.getChgrSttsCd())).count();
    }

    public Charger find(String chgrMngNo) {
        return chargerMapper.selectCharger(chgrMngNo);
    }

    public Charger get(String chgrMngNo) {
        Charger charger = find(chgrMngNo);
        if (charger == null) {
            throw new ApiException(HttpStatus.NOT_FOUND, "충전기 정보가 없습니다: " + chgrMngNo);
        }
        return charger;
    }

    public ChargerStatusHistory saveStatus(String chgrMngNo, ChargerStatusUpdate u) {
        chargerMapper.updateChargerStatus(chgrMngNo, u.chgrSttsCd(), u.sttsUpdDt(), u.lastChrgBgngDt(),
                u.lastChrgEndDt(), u.nowChrgBgngDt(), properties.getSystemUserId());
        Charger saved = find(chgrMngNo);
        ChargerStatusHistory history = new ChargerStatusHistory();
        history.setChgrMngNo(chgrMngNo);
        history.setInstId(saved.getInstId());
        history.setChrstnId(saved.getChrstnId());
        history.setChgrId(saved.getChgrId());
        history.setChgrSttsCd(saved.getChgrSttsCd());
        history.setSttsUpdDt(saved.getSttsUpdDt());
        history.setLastChrgBgngDt(saved.getLastChrgBgngDt());
        history.setLastChrgEndDt(saved.getLastChrgEndDt());
        history.setNowChrgBgngDt(saved.getNowChrgBgngDt());
        chargerMapper.insertChargerStatus(history);
        return history;
    }

    public void updateInfo(String chgrMngNo, ChargerInfoUpdate info) {
        chargerMapper.updateInfo(chgrMngNo, info, properties.getSystemUserId());
    }

    public void markSynced(String chgrMngNo, LocalDateTime syncDt) {
        chargerMapper.updateSyncDt(chgrMngNo, syncDt);
    }

    public Map<String, Long> statusSummary() {
        return all().stream().collect(Collectors.groupingBy(c -> c.getChgrSttsCd() == null ? "0" : c.getChgrSttsCd(),
                TreeMap::new, Collectors.counting()));
    }
}
