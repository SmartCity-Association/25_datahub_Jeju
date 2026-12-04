package net.jwsi.datahub.situation.mapper;

import java.time.LocalDateTime;
import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import net.jwsi.datahub.situation.vo.NormEvent;

@Mapper
public interface NormEventMapper {
    int insertEvent(NormEvent event);

    NormEvent selectPrevCo2(@Param("dvcMngNo") String dvcMngNo, @Param("before") LocalDateTime before,
            @Param("after") LocalDateTime after);

    int countRecentSame(@Param("dvcMngNo") String dvcMngNo, @Param("evtTypeCd") String evtTypeCd,
            @Param("from") LocalDateTime from, @Param("to") LocalDateTime to);

    int countDuplicate(@Param("dpcnId") String dpcnId, @Param("from") LocalDateTime from,
            @Param("to") LocalDateTime to);

    int countDpcn(@Param("dpcnId") String dpcnId);

    List<NormEvent> selectBySituation(@Param("sttnId") String sttnId);

    List<NormEvent> selectUnlinkedEvents(@Param("zoneId") String zoneId, @Param("from") LocalDateTime from,
            @Param("to") LocalDateTime to, @Param("excludeEvtId") Long excludeEvtId);
}
