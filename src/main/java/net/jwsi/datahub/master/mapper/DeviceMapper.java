package net.jwsi.datahub.master.mapper;

import java.time.LocalDateTime;
import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import net.jwsi.datahub.master.vo.Device;

@Mapper
public interface DeviceMapper {
    List<Device> selectDeviceList(@Param("prkMngId") String prkMngId, @Param("zoneId") String zoneId,
            @Param("dvcMngNo") String dvcMngNo, @Param("dvcTypeCd") String dvcTypeCd, @Param("operYn") String operYn);

    Device selectDevice(@Param("dvcMngNo") String dvcMngNo);

    String selectMaxDeviceNo(@Param("prefix") String prefix);

    int insertDevice(Device device);

    int updateDevice(Device device);

    int updateLastReceiveDt(@Param("dvcMngNo") String dvcMngNo, @Param("rcptnDt") LocalDateTime rcptnDt);

    List<Device> selectSilentDevices(@Param("dvcTypeCds") List<String> dvcTypeCds,
            @Param("before") LocalDateTime before);
}
