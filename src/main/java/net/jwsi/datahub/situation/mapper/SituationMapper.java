package net.jwsi.datahub.situation.mapper;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import net.jwsi.datahub.situation.vo.Situation;
import net.jwsi.datahub.situation.vo.SituationSearch;

@Mapper
public interface SituationMapper {
    List<Situation> selectOpenSituations(@Param("zoneId") String zoneId);

    Situation selectSituation(@Param("sttnId") String sttnId);

    int insertSituation(Situation situation);

    int updateSituation(Situation situation);

    List<Situation> selectHoldingSituations(@Param("zoneId") String zoneId, @Param("since") LocalDateTime since);

    List<Situation> selectIdleSituations(@Param("before") LocalDateTime before);

    int closeIdleSituation(@Param("sttnId") String sttnId, @Param("endDt") LocalDateTime endDt,
            @Param("before") LocalDateTime before);

    int updateSituationStatus(@Param("sttnId") String sttnId, @Param("sttnSttsCd") String sttnSttsCd,
            @Param("endDt") LocalDateTime endDt);

    int insertSituationEvent(@Param("sttnEvtId") String sttnEvtId, @Param("sttnId") String sttnId,
            @Param("evtId") Long evtId, @Param("bssRoleCd") String bssRoleCd, @Param("lnkgYn") String lnkgYn,
            @Param("tmDiffVl") BigDecimal tmDiffVl, @Param("exclRsn") String exclRsn);

    int updateSituationEventRole(@Param("sttnId") String sttnId, @Param("evtId") Long evtId,
            @Param("bssRoleCd") String bssRoleCd, @Param("lnkgYn") String lnkgYn,
            @Param("tmDiffVl") BigDecimal tmDiffVl, @Param("exclRsn") String exclRsn);

    List<Situation> selectSituationList(SituationSearch search);

    long countSituationList(SituationSearch search);
}
