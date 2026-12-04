package net.jwsi.datahub.common.api;

import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.atomic.AtomicInteger;

import com.fasterxml.jackson.annotation.JsonInclude;

import lombok.Getter;
import net.jwsi.datahub.common.util.DateTimes;

@Getter
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiResponse<T> {
    private static final DateTimeFormatter ID_FORMAT = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
    private static final DateTimeFormatter DT_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ssXXX");
    private static final AtomicInteger SEQ = new AtomicInteger();

    private final String responseId;
    private final String responseDt;
    private final String statusCode;
    private final String statusName;
    private final String message;
    private final Long totalCount;
    private final T data;

    private ApiResponse(int status, String message, Long totalCount, T data) {
        OffsetDateTime now = OffsetDateTime.now(DateTimes.KST);
        this.responseId = now.format(ID_FORMAT) + String.format("%03d", SEQ.incrementAndGet() % 1000);
        this.responseDt = now.format(DT_FORMAT);
        this.statusCode = String.valueOf(status);
        this.statusName = status < 300 ? "success" : "fail";
        this.message = message;
        this.totalCount = totalCount;
        this.data = data;
    }

    public static <T> ApiResponse<T> ok(T data) {
        return new ApiResponse<>(200, null, null, data);
    }

    public static <T> ApiResponse<T> page(T data, long totalCount) {
        return new ApiResponse<>(200, null, totalCount, data);
    }

    public static ApiResponse<Void> ok() {
        return new ApiResponse<>(200, null, null, null);
    }

    public static ApiResponse<Void> fail(int status, String message) {
        return new ApiResponse<>(status, message, null, null);
    }
}
