package net.jwsi.datahub.master.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import net.jwsi.datahub.auth.service.CurrentUser;
import net.jwsi.datahub.common.api.ApiException;
import net.jwsi.datahub.common.util.Texts;
import net.jwsi.datahub.master.mapper.DeviceMapper;
import net.jwsi.datahub.master.mapper.ParkingMapper;
import net.jwsi.datahub.master.vo.Device;

@Service
@RequiredArgsConstructor
public class DeviceService {
    private static final Map<String, String> NO_PREFIX = Map.of(
            "01", "CT", "02", "SS", "03", "TH", "04", "CO", "05", "AB", "06", "EV");

    private final DeviceMapper deviceMapper;
    private final ParkingMapper parkingMapper;
    private final CurrentUser currentUser;

    public List<Device> list(String prkMngId, String zoneId, String dvcMngNo, String dvcTypeCd, String operYn) {
        return deviceMapper.selectDeviceList(prkMngId, zoneId, dvcMngNo, dvcTypeCd, operYn);
    }

    public List<Device> inParking(String prkMngId) {
        return list(prkMngId, null, null, null, null);
    }

    public Device find(String dvcMngNo) {
        return deviceMapper.selectDevice(dvcMngNo);
    }

    public void markReceived(String dvcMngNo, LocalDateTime at) {
        deviceMapper.updateLastReceiveDt(dvcMngNo, at);
    }

    public List<Device> silentSince(List<String> dvcTypeCds, LocalDateTime before) {
        return deviceMapper.selectSilentDevices(dvcTypeCds, before);
    }

    @Transactional
    public Device save(Device device) {
        if (parkingMapper.selectZone(device.getZoneId()) == null) {
            throw new ApiException(HttpStatus.NOT_FOUND, "구역 정보가 없습니다: " + device.getZoneId());
        }
        String userId = currentUser.id();
        if (Texts.isBlank(device.getDvcMngNo())) {
            device.setDvcMngNo(nextDeviceNo(device));
            device.setRgtrId(userId);
            deviceMapper.insertDevice(device);
        } else {
            if (find(device.getDvcMngNo()) == null) {
                throw new ApiException(HttpStatus.NOT_FOUND, "장치 정보가 없습니다: " + device.getDvcMngNo());
            }
            device.setMdfrId(userId);
            deviceMapper.updateDevice(device);
        }
        return find(device.getDvcMngNo());
    }

    private String nextDeviceNo(Device device) {
        String type = NO_PREFIX.get(device.getDvcTypeCd());
        if (type == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "정의되지 않은 장치유형코드: " + device.getDvcTypeCd());
        }
        String digits = device.getZoneId().replaceAll("\\D", "");
        String prefix = type + "-" + digits.substring(Math.max(0, digits.length() - 4)) + "-";
        String max = deviceMapper.selectMaxDeviceNo(prefix);
        int next = max == null ? 1 : Integer.parseInt(max.substring(prefix.length())) + 1;
        return prefix + String.format("%02d", next);
    }
}
