package com.example.qna.exception;

import com.example.qna.dto.ApiResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingRequestHeaderException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

// 컨트롤러에서 올라온 예외를 상태 코드와 공통 응답 형식으로 바꿉니다.
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(NotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ApiResponse<Void> handleNotFound(NotFoundException e) {
        return ApiResponse.error("NOT_FOUND", e.getMessage());
    }

    @ExceptionHandler(ForbiddenException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public ApiResponse<Void> handleForbidden(ForbiddenException e) {
        return ApiResponse.error("FORBIDDEN", e.getMessage());
    }

    // 로그인하지 않았거나 로그인에 실패하면 401입니다.
    @ExceptionHandler(UnauthenticatedException.class)
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    public ApiResponse<Void> handleUnauthenticated(UnauthenticatedException e) {
        return ApiResponse.error("UNAUTHENTICATED", e.getMessage());
    }

    // 이미 가입된 이메일이면 409입니다.
    @ExceptionHandler(DuplicateEmailException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ApiResponse<Void> handleDuplicateEmail(DuplicateEmailException e) {
        return ApiResponse.error("DUPLICATE_EMAIL", e.getMessage());
    }

    // 자기 번호를 적지 않으면 400입니다.
    @ExceptionHandler(MissingRequestHeaderException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiResponse<Void> handleMissingHeader(MissingRequestHeaderException e) {
        return ApiResponse.error("MISSING_HEADER", "필수 헤더가 없습니다: " + e.getHeaderName());
    }

    // 요청 본문 검증(@Valid)에 실패하면 400입니다.
    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiResponse<Void> handleValidation(MethodArgumentNotValidException e) {
        String message = e.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .findFirst()
                .orElse("요청 값이 올바르지 않습니다");
        return ApiResponse.error("INVALID_INPUT", message);
    }

    // 위에서 잡지 못한 모든 예외는 500입니다.
    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public ApiResponse<Void> handleUnexpected(Exception e) {
        log.error("처리하지 못한 예외가 발생했습니다", e);
        return ApiResponse.error("INTERNAL_ERROR", "서버 내부 오류가 발생했습니다");
    }
}
