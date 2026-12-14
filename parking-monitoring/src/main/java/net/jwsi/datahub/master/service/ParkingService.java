package net.jwsi.datahub.master.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import net.jwsi.datahub.common.api.ApiException;
import net.jwsi.datahub.incident.mapper.IncidentMapper;
import net.jwsi.datahub.master.dto.ParkingDetail;
import net.jwsi.datahub.master.mapper.ParkingMapper;
import net.jwsi.datahub.master.vo.ParkingLot;
import net.jwsi.datahub.master.vo.ParkingZone;

@Service
@RequiredArgsConstructor
public class ParkingService {
    private static final int RECENT_EVENT_COUNT = 10;

    private final ParkingMapper parkingMapper;
    private final ChargerService chargerService;
    private final DeviceService deviceService;
    private final IncidentMapper incidentMapper;

    public List<ParkingLot> list(String keyword, String prkMngId, String pkltNm, String rdnmadrNm) {
        return parkingMapper.selectParkingList(keyword, prkMngId, pkltNm, rdnmadrNm);
    }

    public ParkingLot get(String prkMngId) {
        ParkingLot lot = parkingMapper.selectParking(prkMngId);
        if (lot == null) {
            throw new ApiException(HttpStatus.NOT_FOUND, "주차장 정보가 없습니다: " + prkMngId);
        }
        return lot;
    }

    public ParkingDetail detail(String prkMngId) {
        return new ParkingDetail(get(prkMngId), zones(prkMngId), chargerService.inParking(prkMngId),
                deviceService.inParking(prkMngId), incidentMapper.selectRecentByLot(prkMngId, RECENT_EVENT_COUNT));
    }

    public List<ParkingZone> zones(String prkMngId) {
        return parkingMapper.selectZoneList(prkMngId);
    }

    public ParkingZone findZone(String zoneId) {
        return parkingMapper.selectZone(zoneId);
    }
}
