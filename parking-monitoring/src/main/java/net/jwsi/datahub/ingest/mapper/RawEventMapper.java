package net.jwsi.datahub.ingest.mapper;

import java.time.LocalDateTime;
import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import net.jwsi.datahub.ingest.vo.RawEvent;
import net.jwsi.datahub.ingest.vo.RawEventSearch;

@Mapper
public interface RawEventMapper {
    int insertVideo(RawEvent event);

    int insertSound(RawEvent event);

    int insertCo2(RawEvent event);

    List<RawEvent> selectBySituation(@Param("sttnId") String sttnId);

    List<RawEvent> selectList(RawEventSearch search);

    long countList(RawEventSearch search);

    LocalDateTime selectLastOcrnDt(@Param("sensorKind") String sensorKind);

    RawEvent selectSnapshotKey(@Param("sensorKind") String sensorKind, @Param("evtNo") long evtNo);
}
