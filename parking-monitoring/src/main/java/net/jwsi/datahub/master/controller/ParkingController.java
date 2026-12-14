package net.jwsi.datahub.master.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;
import net.jwsi.datahub.common.api.ApiResponse;
import net.jwsi.datahub.config.DatahubProperties;
import net.jwsi.datahub.master.dto.ParkingDetail;
import net.jwsi.datahub.master.service.ParkingService;
import net.jwsi.datahub.master.vo.ParkingLot;
import net.jwsi.datahub.master.vo.ParkingZone;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ParkingController {
    private final ParkingService parkingService;
    private final DatahubProperties properties;

    @GetMapping("/parking/list")
    public ApiResponse<List<ParkingLot>> list(@RequestParam(required = false) String keyword,
            @RequestParam(required = false) String prkMngId, @RequestParam(required = false) String pkltNm,
            @RequestParam(required = false) String rdnmadrNm) {
        List<ParkingLot> list = parkingService.list(keyword, prkMngId, pkltNm, rdnmadrNm);
        return ApiResponse.page(list, list.size());
    }

    @GetMapping("/parking/view")
    public ApiResponse<ParkingDetail> view(@RequestParam String prkMngId) {
        return ApiResponse.ok(parkingService.detail(prkMngId));
    }

    @GetMapping("/zone/list")
    public ApiResponse<List<ParkingZone>> zones(@RequestParam(required = false) String prkMngId) {
        List<ParkingZone> list = parkingService.zones(prkMngId);
        return ApiResponse.page(list, list.size());
    }

    @GetMapping("/map/config")
    public ApiResponse<DatahubProperties.MapConfig> mapConfig() {
        return ApiResponse.ok(properties.getMap());
    }
}
