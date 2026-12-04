package net.jwsi.datahub.master.mapper;

import java.time.LocalDateTime;
import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import net.jwsi.datahub.master.dto.ChargerInfoUpdate;
import net.jwsi.datahub.master.vo.Charger;
import net.jwsi.datahub.master.vo.ChargerStatusHistory;

@Mapper
public interface ChargerMapper {
    List<Charger> selectChargerList(@Param("prkMngId") String prkMngId, @Param("zoneId") String zoneId,
            @Param("chgrSttsCd") String chgrSttsCd, @Param("chgrMngNo") String chgrMngNo,
            @Param("chrstnNm") String chrstnNm);

    Charger selectCharger(@Param("chgrMngNo") String chgrMngNo);

    int updateChargerStatus(@Param("chgrMngNo") String chgrMngNo, @Param("chgrSttsCd") String chgrSttsCd,
            @Param("sttsUpdDt") LocalDateTime sttsUpdDt, @Param("lastChrgBgngDt") LocalDateTime lastChrgBgngDt,
            @Param("lastChrgEndDt") LocalDateTime lastChrgEndDt, @Param("nowChrgBgngDt") LocalDateTime nowChrgBgngDt,
            @Param("userId") String userId);

    int insertChargerStatus(ChargerStatusHistory history);

    int updateSyncDt(@Param("chgrMngNo") String chgrMngNo, @Param("syncDt") LocalDateTime syncDt);

    int updateInfo(@Param("chgrMngNo") String chgrMngNo, @Param("info") ChargerInfoUpdate info,
            @Param("userId") String userId);
}
