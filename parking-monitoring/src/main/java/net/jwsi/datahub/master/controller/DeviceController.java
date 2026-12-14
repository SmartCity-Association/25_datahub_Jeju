package net.jwsi.datahub.master.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import net.jwsi.datahub.auth.service.RequireWrite;
import net.jwsi.datahub.common.api.ApiResponse;
import net.jwsi.datahub.master.service.DeviceService;
import net.jwsi.datahub.master.vo.Device;

@RestController
@RequestMapping("/api/device")
@RequiredArgsConstructor
public class DeviceController {
    private final DeviceService deviceService;

    @GetMapping("/list")
    public ApiResponse<List<Device>> list(@RequestParam(required = false) String prkMngId,
            @RequestParam(required = false) String zoneId, @RequestParam(required = false) String dvcMngNo,
            @RequestParam(required = false) String dvcTypeCd, @RequestParam(required = false) String operYn) {
        List<Device> list = deviceService.list(prkMngId, zoneId, dvcMngNo, dvcTypeCd, operYn);
        return ApiResponse.page(list, list.size());
    }

    @RequireWrite("/ops/device")
    @PostMapping("/save")
    public ApiResponse<Device> save(@Valid @RequestBody Device device) {
        return ApiResponse.ok(deviceService.save(device));
    }
}
