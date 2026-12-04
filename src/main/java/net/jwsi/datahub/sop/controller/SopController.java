package net.jwsi.datahub.sop.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import net.jwsi.datahub.auth.service.RequireWrite;
import net.jwsi.datahub.common.api.ApiException;
import net.jwsi.datahub.common.api.ApiResponse;
import net.jwsi.datahub.sop.dto.SopFulfillRequest;
import net.jwsi.datahub.sop.dto.SopSaveRequest;
import net.jwsi.datahub.sop.service.SopManageService;
import net.jwsi.datahub.sop.service.SopService;
import net.jwsi.datahub.sop.vo.Sop;
import net.jwsi.datahub.sop.vo.SopMapping;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class SopController {
    private final SopService sopService;
    private final SopManageService sopManageService;

    @GetMapping("/sop/list")
    public ApiResponse<List<Sop>> list(@RequestParam(required = false) String sttnCd,
            @RequestParam(required = false) String minRiskLvlCd, @RequestParam(required = false) String useYn) {
        List<Sop> list = sopManageService.list(sttnCd, minRiskLvlCd, useYn);
        return ApiResponse.page(list, list.size());
    }

    @GetMapping("/sop/mappings")
    public ApiResponse<List<SopMapping>> mappings() {
        return ApiResponse.ok(sopManageService.mappings());
    }

    @RequireWrite("/ops/sop")
    @PostMapping("/sop/save")
    public ApiResponse<Sop> save(@Valid @RequestBody SopSaveRequest request) {
        return ApiResponse.ok(sopManageService.save(request));
    }

    @GetMapping("/sopCheck/list")
    public ApiResponse<Sop> checklist(@RequestParam(required = false) Long sopMngNo,
            @RequestParam(required = false) Long fnlevtNo) {
        if (fnlevtNo != null) {
            return ApiResponse.ok(sopService.checklistForIncident(fnlevtNo));
        }
        if (sopMngNo == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "sopMngNo 또는 fnlevtNo 가 필요합니다.");
        }
        return ApiResponse.ok(sopManageService.getWithItems(sopMngNo));
    }

    @PostMapping("/sopFulfill/save")
    public ApiResponse<Sop> fulfill(@Valid @RequestBody SopFulfillRequest request) {
        return ApiResponse.ok(sopService.fulfill(request));
    }
}
