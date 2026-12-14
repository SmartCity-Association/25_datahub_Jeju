package net.jwsi.datahub.common.util;

import java.time.LocalDate;

import org.springframework.http.HttpStatus;

import net.jwsi.datahub.common.api.ApiException;

public final class DateRanges {
    public static final String REVERSED = "조회 시작일이 종료일보다 늦습니다. 시작일을 종료일 이전으로 지정하십시오.";
    public static final String TOO_LONG = "조회 기간은 최대 1년입니다. 기간을 줄여 다시 조회하십시오.";

    private DateRanges() {
    }

    public static void check(LocalDate from, LocalDate to) {
        if (from.isAfter(to)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, REVERSED);
        }
        if (from.isBefore(to.minusYears(1))) {
            throw new ApiException(HttpStatus.BAD_REQUEST, TOO_LONG);
        }
    }
}
