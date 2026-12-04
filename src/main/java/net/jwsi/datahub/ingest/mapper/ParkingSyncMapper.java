package net.jwsi.datahub.ingest.mapper;

import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface ParkingSyncMapper {
    List<String> selectParkingIds();

    int updateFacility(@Param("v") Map<String, Object> values);

    int upsertOperation(@Param("v") Map<String, Object> values);

    int upsertRealtime(@Param("v") Map<String, Object> values);

    int insertSyncHistory(@Param("rsltCd") String rsltCd, @Param("count") int count, @Param("errCn") String errCn);
}
