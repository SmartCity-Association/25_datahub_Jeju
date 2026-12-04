package net.jwsi.datahub.common.api;

import java.util.stream.Collectors;

import org.springframework.beans.TypeMismatchException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestControllerAdvice
public class ApiExceptionHandler {
    @ExceptionHandler(ApiException.class)
    public ResponseEntity<ApiResponse<Void>> handleApi(ApiException e) {
        return ResponseEntity.status(e.getStatus()).body(ApiResponse.fail(e.getStatus().value(), e.getMessage()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Void>> handleValidation(MethodArgumentNotValidException e) {
        String message = e.getBindingResult().getFieldErrors().stream()
                .map(f -> f.getField() + ": " + f.getDefaultMessage())
                .collect(Collectors.joining(", "));
        return ResponseEntity.badRequest().body(ApiResponse.fail(400, message));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiResponse<Void>> handleUnreadable(HttpMessageNotReadableException e) {
        return ResponseEntity.badRequest().body(ApiResponse.fail(400, "요청 전문을 해석할 수 없습니다."));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiResponse<Void>> handleIllegalArgument(IllegalArgumentException e) {
        log.warn("잘못된 요청값 ({})", e.getClass().getSimpleName());
        log.debug("잘못된 요청값 상세", e);
        return ResponseEntity.badRequest().body(ApiResponse.fail(400, "요청값이 올바르지 않습니다."));
    }

    @ExceptionHandler(TypeMismatchException.class)
    public ResponseEntity<ApiResponse<Void>> handleTypeMismatch(TypeMismatchException e) {
        log.warn("요청값 형식 오류 ({})", e.getPropertyName());
        return ResponseEntity.badRequest().body(ApiResponse.fail(400, "요청값 형식이 올바르지 않습니다."));
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiResponse<Void>> handleIntegrity(DataIntegrityViolationException e) {
        log.warn("데이터 무결성 오류 ({})", e.getMostSpecificCause().getClass().getSimpleName());
        log.debug("데이터 무결성 오류 상세", e);
        return ResponseEntity.badRequest().body(ApiResponse.fail(400, "참조 데이터 또는 입력값 제약조건 오류입니다."));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Void>> handleUnexpected(Exception e) {
        if (e instanceof ErrorResponse standard) {
            int status = standard.getStatusCode().value();
            log.warn("API 요청 오류 {} ({})", status, e.getClass().getSimpleName());
            log.debug("API 요청 오류 상세", e);
            return ResponseEntity.status(status).body(ApiResponse.fail(status, "요청을 처리할 수 없습니다."));
        }
        log.error("API 처리 중 오류", e);
        return ResponseEntity.internalServerError().body(ApiResponse.fail(500, "서버 오류가 발생했습니다."));
    }
}
