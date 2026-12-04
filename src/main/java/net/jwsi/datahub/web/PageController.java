package net.jwsi.datahub.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;


@Controller
public class PageController {
    @GetMapping("/")
    public String home() {
        return "redirect:/monitoring";
    }

    @GetMapping("/monitoring")
    public String monitoring(Model model) {
        return page(model, "monitoring", "통합 모니터링", "통합 모니터링", "제주 공영주차장 실시간 감시 현황");
    }

    @GetMapping("/events/situation")
    public String situations(Model model) {
        return page(model, "events/situation", "이벤트 관리", "현장 상황 관리",
                "관제 이벤트가 되지 않은 관심 단계를 포함해 모든 현장상황과 위험도 산정 과정을 조회할 수 있습니다.");
    }

    @GetMapping("/events/raw")
    public String rawEvents(Model model) {
        return page(model, "events/raw", "이벤트 관리", "원천 이벤트 관리",
                "공영주차장에 설치된 다중센서에서 전달된 이벤트 정보를 조회할 수 있습니다.");
    }

    @GetMapping("/events/final")
    public String finalEvents(Model model) {
        return page(model, "events/final", "이벤트 관리", "최종 이벤트 관리", "검증 과정을 거친 최종 판단 이벤트 목록을 확인합니다.");
    }

    @GetMapping("/external/link")
    public String link(Model model) {
        return page(model, "external/link", "외부 데이터 관리", "데이터 연계 현황",
                "외부 데이터 연계 수집 주기와 데이터 동기화 현황을 조회할 수 있습니다.");
    }

    @GetMapping("/external/parking")
    public String parking(Model model) {
        return page(model, "external/parking", "외부 데이터 관리", "공영주차장 정보", "감시대응 대상 공영주차장 상세정보를 조회할 수 있습니다.");
    }

    @GetMapping("/external/charger")
    public String charger(Model model) {
        return page(model, "external/charger", "외부 데이터 관리", "EV 충전기 정보",
                "감시대응 대상 공영주차장에 설치된 EV 충전기 상태와 상세정보를 조회할 수 있습니다.");
    }

    @GetMapping("/ops/device")
    public String device(Model model) {
        return page(model, "ops/device", "운영 관리", "인프라 관리", "공영주차장에 설치된 현장 기기의 정보를 관리할 수 있습니다.");
    }

    @GetMapping("/ops/rule")
    public String rule(Model model) {
        return page(model, "ops/rule", "운영 관리", "위험도 규칙 관리",
                "주차장별 위험도 산정 규칙 버전과 이벤트 기본점수·보정·상하한 규칙을 조회할 수 있습니다.");
    }

    @GetMapping("/ops/sop")
    public String sop(Model model) {
        return page(model, "ops/sop", "운영 관리", "SOP 관리", "위험 단계 및 이벤트 유형별로 등록된 대응 절차 관련 정보를 관리할 수 있습니다.");
    }

    @GetMapping("/stats")
    public String stats(Model model) {
        return page(model, "stats", "통계 및 분석", "통계 및 분석", "기간별 위험 발생 추이 및 통계 리포트를 제공합니다.");
    }

    private static String page(Model model, String view, String category, String title, String description) {
        model.addAttribute("pageCategory", category);
        model.addAttribute("pageTitle", title);
        model.addAttribute("pageDescription", description);
        return view;
    }
}
