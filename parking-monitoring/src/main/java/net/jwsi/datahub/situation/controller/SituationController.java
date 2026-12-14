package net.jwsi.datahub.situation.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;
import net.jwsi.datahub.common.api.ApiResponse;
import net.jwsi.datahub.situation.dto.SituationDetail;
import net.jwsi.datahub.situation.service.SituationQueryService;
import net.jwsi.datahub.situation.vo.Situation;
import net.jwsi.datahub.situation.vo.SituationSearch;

@RestController
@RequestMapping("/api/situation")
@RequiredArgsConstructor
public class SituationController {
    private final SituationQueryService situationQueryService;

    @GetMapping("/list")
    public ApiResponse<List<Situation>> list(SituationSearch search) {
        search.checkRange();
        return ApiResponse.page(situationQueryService.list(search), situationQueryService.count(search));
    }

    @GetMapping("/view")
    public ApiResponse<SituationDetail> view(@RequestParam String sttnId) {
        return ApiResponse.ok(situationQueryService.detail(sttnId));
    }
}
