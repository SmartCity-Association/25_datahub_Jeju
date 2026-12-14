package net.jwsi.datahub.incident.mapper;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface IncidentStatsMapper {
    List<Map<String, Object>> statsByColumn(@Param("column") String column, @Param("from") LocalDateTime from,
            @Param("to") LocalDateTime to, @Param("prkMngId") String prkMngId);

    List<Map<String, Object>> statsByLot(@Param("from") LocalDateTime from, @Param("to") LocalDateTime to);

    List<Map<String, Object>> statsDaily(@Param("from") LocalDateTime from, @Param("to") LocalDateTime to,
            @Param("prkMngId") String prkMngId);

    List<Map<String, Object>> statsHourly(@Param("from") LocalDateTime from, @Param("to") LocalDateTime to,
            @Param("prkMngId") String prkMngId);

    Map<String, Object> statsProcessingTime(@Param("from") LocalDateTime from, @Param("to") LocalDateTime to,
            @Param("prkMngId") String prkMngId);

    List<Map<String, Object>> statsOpenByRisk(@Param("today") LocalDateTime today);
}
