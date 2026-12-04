package net.jwsi.datahub.master.controller;

import java.util.List;
import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;
import net.jwsi.datahub.common.api.ApiResponse;
import net.jwsi.datahub.master.service.ChargerService;
import net.jwsi.datahub.master.vo.Charger;

@RestController
@RequestMapping("/api/chgr")
@RequiredArgsConstructor
public class ChargerController {
    private final ChargerService chargerService;

    @GetMapping("/list")
    public ApiResponse<List<Charger>> list(@RequestParam(required = false) String prkMngId,
            @RequestParam(required = false) String zoneId, @RequestParam(required = false) String chgrSttsCd,
            @RequestParam(required = false) String chgrMngNo, @RequestParam(required = false) String chrstnNm) {
        List<Charger> list = chargerService.list(prkMngId, zoneId, chgrSttsCd, chgrMngNo, chrstnNm);
        return ApiResponse.page(list, list.size());
    }

    @GetMapping("/view")
    public ApiResponse<Charger> view(@RequestParam String chgrMngNo) {
        return ApiResponse.ok(chargerService.get(chgrMngNo));
    }

    @GetMapping("/summary")
    public ApiResponse<Map<String, Long>> summary() {
        return ApiResponse.ok(chargerService.statusSummary());
    }
}
