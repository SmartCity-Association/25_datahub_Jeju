package net.jwsi.datahub.master.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import net.jwsi.datahub.master.vo.ParkingLot;
import net.jwsi.datahub.master.vo.ParkingZone;

@Mapper
public interface ParkingMapper {
    List<ParkingLot> selectParkingList(@Param("keyword") String keyword, @Param("prkMngId") String prkMngId,
            @Param("pkltNm") String pkltNm, @Param("rdnmadrNm") String rdnmadrNm);

    ParkingLot selectParking(@Param("prkMngId") String prkMngId);

    List<ParkingZone> selectZoneList(@Param("prkMngId") String prkMngId);

    ParkingZone selectZone(@Param("zoneId") String zoneId);
}
