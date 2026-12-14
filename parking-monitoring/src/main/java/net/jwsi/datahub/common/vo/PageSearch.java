package net.jwsi.datahub.common.vo;

import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;

import lombok.Getter;
import lombok.Setter;
import net.jwsi.datahub.common.util.DateRanges;

@Getter
@Setter
public abstract class PageSearch {
    private static final int MAX_PAGE_SIZE = 200;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate fromYmd;
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate toYmd;
    private int pageNo = 1;
    private int pageSize = 20;

    public int getPageSize() {
        return Math.min(Math.max(pageSize, 1), MAX_PAGE_SIZE);
    }

    public int getOffset() {
        return (Math.max(pageNo, 1) - 1) * getPageSize();
    }

    public LocalDate getFromYmd() {
        return fromYmd == null ? LocalDate.now() : fromYmd;
    }

    public LocalDate getToYmdExclusive() {
        return (toYmd == null ? LocalDate.now() : toYmd).plusDays(1);
    }

    public void checkRange() {
        DateRanges.check(getFromYmd(), getToYmdExclusive().minusDays(1));
    }
}
