package net.jwsi.datahub.incident.controller;

import java.util.List;
import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import net.jwsi.datahub.common.api.ApiResponse;
import net.jwsi.datahub.incident.dto.IncidentDetail;
import net.jwsi.datahub.incident.dto.StatusUpdateRequest;
import net.jwsi.datahub.incident.service.IncidentService;
import net.jwsi.datahub.incident.service.IncidentStatusService;
import net.jwsi.datahub.incident.vo.ActionResult;
import net.jwsi.datahub.incident.vo.FinalEvent;
import net.jwsi.datahub.incident.vo.IncidentSearch;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class IncidentController {
    private final IncidentService incidentService;
    private final IncidentStatusService incidentStatusService;

    @GetMapping("/incident/list")
    public ApiResponse<List<FinalEvent>> list(IncidentSearch search) {
        search.checkRange();
        return ApiResponse.page(incidentService.list(search), incidentService.count(search));
    }

    @GetMapping("/incident/statusCounts")
    public ApiResponse<List<Map<String, Object>>> statusCounts(IncidentSearch search) {
        search.checkRange();
        return ApiResponse.ok(incidentService.countByStatus(search));
    }

    @GetMapping("/incident/pending")
    public ApiResponse<List<FinalEvent>> pending(@RequestParam(defaultValue = "20") int limit) {
        return ApiResponse.ok(incidentService.pending(Math.min(Math.max(limit, 1), 100)));
    }

    @GetMapping("/incident/view")
    public ApiResponse<IncidentDetail> view(@RequestParam Long fnlevtNo) {
        return ApiResponse.ok(incidentService.detail(fnlevtNo));
    }

    @PostMapping("/incident/statusUpdate")
    public ApiResponse<IncidentDetail> statusUpdate(@Valid @RequestBody StatusUpdateRequest request) {
        return ApiResponse.ok(incidentStatusService.change(request.fnlevtNo(), request.prcsSttsCd(),
                request.prcsMemo()));
    }

    @PostMapping("/actnRslt/save")
    public ApiResponse<List<ActionResult>> saveActionResult(@Valid @RequestBody ActionResult result) {
        return ApiResponse.ok(incidentService.saveActionResult(result));
    }
}
