package net.jwsi.datahub.common.util;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;

import net.jwsi.datahub.common.api.ApiException;

class DateRangesTest {

    @Test
    void reversedRangeRejected() {
        assertThatThrownBy(() -> DateRanges.check(LocalDate.of(2026, 11, 9), LocalDate.of(2026, 11, 1)))
                .isInstanceOf(ApiException.class)
                .hasMessage(DateRanges.REVERSED);
    }

    @Test
    void rangeLongerThanOneYearRejected() {
        assertThatThrownBy(() -> DateRanges.check(LocalDate.of(2025, 11, 8), LocalDate.of(2026, 11, 9)))
                .isInstanceOf(ApiException.class)
                .hasMessage(DateRanges.TOO_LONG);
    }

    @Test
    void sameDayAndExactlyOneYearAllowed() {
        assertThatCode(() -> DateRanges.check(LocalDate.of(2026, 11, 9), LocalDate.of(2026, 11, 9)))
                .doesNotThrowAnyException();
        assertThatCode(() -> DateRanges.check(LocalDate.of(2025, 11, 9), LocalDate.of(2026, 11, 9)))
                .doesNotThrowAnyException();
    }
}
