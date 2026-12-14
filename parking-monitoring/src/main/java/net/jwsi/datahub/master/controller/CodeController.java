package net.jwsi.datahub.master.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;
import net.jwsi.datahub.common.api.ApiResponse;
import net.jwsi.datahub.master.service.DataLinkService;
import net.jwsi.datahub.master.service.SysCodeService;
import net.jwsi.datahub.master.vo.DataLink;
import net.jwsi.datahub.master.vo.SysCode;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class CodeController {
    private final SysCodeService sysCodeService;
    private final DataLinkService dataLinkService;

    @GetMapping("/sysCode/list")
    public ApiResponse<List<SysCode>> sysCodes(@RequestParam(required = false) String cdGroupId) {
        return ApiResponse.ok(sysCodeService.list(cdGroupId));
    }

    @GetMapping("/link/list")
    public ApiResponse<List<DataLink>> links(@RequestParam(required = false) String linkDataTypeCd,
            @RequestParam(required = false) String linkSttsCd, @RequestParam(required = false) String linkInfoNm) {
        List<DataLink> list = dataLinkService.list(linkDataTypeCd, linkSttsCd, linkInfoNm);
        return ApiResponse.page(list, list.size());
    }
}
