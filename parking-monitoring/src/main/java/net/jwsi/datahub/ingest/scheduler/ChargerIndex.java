package net.jwsi.datahub.ingest.scheduler;

import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import net.jwsi.datahub.common.util.Texts;
import net.jwsi.datahub.master.vo.Charger;

final class ChargerIndex {
    private final Map<String, Charger> byNo = new HashMap<>();
    private final Map<String, Charger> byStation = new HashMap<>();
    private final Set<String> statIds = new LinkedHashSet<>();

    ChargerIndex(List<Charger> chargers) {
        Set<String> ambiguous = new HashSet<>();
        for (Charger c : chargers) {
            byNo.put(c.getChgrMngNo(), c);
            String key = c.getChrstnId() + "|" + c.getChgrId();
            if (byStation.putIfAbsent(key, c) != null) {
                ambiguous.add(key);
            }
            if (c.getChrstnId() != null) {
                statIds.add(c.getChrstnId());
            }
            int sep = c.getChgrMngNo().lastIndexOf('_');
            if (sep > 0) {
                statIds.add(c.getChgrMngNo().substring(0, sep));
            }
        }
        ambiguous.forEach(byStation::remove);
    }

    List<String> statIds() {
        return List.copyOf(statIds);
    }

    Charger find(Map<String, Object> row) {
        String no = Texts.trimToNull(row.get("CHGR_MNG_NO"));
        if (no != null) {
            return byNo.get(no);
        }
        String station = Texts.trimToNull(row.get("CHRSTN_ID"));
        String chgrId = Texts.trimToNull(row.get("CHGR_ID"));
        if (station == null || chgrId == null) {
            return null;
        }
        Charger c = byNo.get(station + "_" + chgrId);
        return c != null ? c : byStation.get(station + "|" + chgrId);
    }
}
