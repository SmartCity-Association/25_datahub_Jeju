package net.jwsi.datahub.master.dto;

import java.util.List;

import net.jwsi.datahub.incident.vo.FinalEvent;
import net.jwsi.datahub.master.vo.Charger;
import net.jwsi.datahub.master.vo.Device;
import net.jwsi.datahub.master.vo.ParkingLot;
import net.jwsi.datahub.master.vo.ParkingZone;

public record ParkingDetail(ParkingLot parking, List<ParkingZone> zones, List<Charger> chargers,
        List<Device> devices, List<FinalEvent> recentEvents) {
}
