package net.jwsi.datahub.situation.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;
import net.jwsi.datahub.auth.service.RequireWrite;
import net.jwsi.datahub.common.api.ApiResponse;
import net.jwsi.datahub.situation.dto.CurrentRule;
import net.jwsi.datahub.situation.service.RuleService;
import net.jwsi.datahub.situation.vo.RiskRule;
import net.jwsi.datahub.situation.vo.RuleVersion;

@RestController
@RequestMapping("/api/rule")
@RequiredArgsConstructor
public class RuleController {
    private final RuleService ruleService;

    @GetMapping("/versions")
    public ApiResponse<List<RuleVersion>> versions(@RequestParam(required = false) String prkMngId) {
        return ApiResponse.ok(ruleService.versions(prkMngId));
    }

    @GetMapping("/current")
    public ApiResponse<CurrentRule> current(@RequestParam String prkMngId) {
        return ApiResponse.ok(ruleService.currentRule(prkMngId));
    }

    @GetMapping("/list")
    public ApiResponse<List<RiskRule>> rules(@RequestParam String prkMngId,
            @RequestParam(required = false) String rulVerId) {
        List<RiskRule> list = ruleService.rules(prkMngId, rulVerId);
        return ApiResponse.page(list, list.size());
    }

    @RequireWrite("/ops/rule")
    @PostMapping("/reload")
    public ApiResponse<Void> reload() {
        ruleService.evict();
        return ApiResponse.ok();
    }
}
