package net.jwsi.datahub.incident.controller;

import java.time.LocalDate;
import java.util.Map;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;
import net.jwsi.datahub.common.api.ApiResponse;
import net.jwsi.datahub.common.util.DateRanges;
import net.jwsi.datahub.incident.service.StatsService;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class StatsController {
    private final StatsService statsService;

    @GetMapping("/incident/statistics")
    public ApiResponse<Map<String, Object>> statistics(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromYmd,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toYmd,
            @RequestParam(required = false) String prkMngId) {
        LocalDate to = toYmd == null ? LocalDate.now() : toYmd;
        LocalDate from = fromYmd == null ? to.minusDays(6) : fromYmd;
        DateRanges.check(from, to);
        return ApiResponse.ok(statsService.statistics(from, to, prkMngId));
    }

    @GetMapping("/dashboard/summary")
    public ApiResponse<Map<String, Object>> dashboard() {
        return ApiResponse.ok(statsService.dashboard());
    }
}
