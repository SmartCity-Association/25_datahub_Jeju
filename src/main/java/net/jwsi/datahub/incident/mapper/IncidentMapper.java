package net.jwsi.datahub.incident.mapper;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import net.jwsi.datahub.incident.vo.FinalEvent;
import net.jwsi.datahub.incident.vo.IncidentNoticeRow;
import net.jwsi.datahub.incident.vo.IncidentSearch;

@Mapper
public interface IncidentMapper {
    int insertFinalEvent(FinalEvent event);

    int updateFromSituation(FinalEvent event);

    int updateStatus(@Param("fnlevtNo") Long fnlevtNo, @Param("prcsSttsCd") String prcsSttsCd,
            @Param("cmptnDt") LocalDateTime cmptnDt, @Param("mdfrId") String mdfrId);

    FinalEvent selectFinalEvent(@Param("fnlevtNo") Long fnlevtNo);

    FinalEvent selectBySituation(@Param("sttnId") String sttnId);

    IncidentNoticeRow selectNotice(@Param("fnlevtNo") Long fnlevtNo);

    List<IncidentNoticeRow> selectNoticesSince(@Param("since") LocalDateTime since);

    List<FinalEvent> selectList(IncidentSearch search);

    long countList(IncidentSearch search);

    List<Map<String, Object>> countByStatus(IncidentSearch search);

    List<FinalEvent> selectRecentByLot(@Param("prkMngId") String prkMngId, @Param("limit") int limit);

    List<FinalEvent> selectPending(@Param("limit") int limit);
}
