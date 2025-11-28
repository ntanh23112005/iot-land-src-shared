package com.iot.iotland.common.exception;

import com.iot.iotland.common.enums.ErrorCode;
import com.iot.iotland.common.handlers.ApiResponse;
import org.springframework.context.support.DefaultMessageSourceResolvable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.BadSqlGrammarException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;

import java.util.stream.Collectors;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler
    public ResponseEntity<ApiResponse<Object>> handleBadSqlGrammarException(BadSqlGrammarException exception) {
        return ResponseEntity.badRequest().body(
                ApiResponse.builder()
                        .success(false)
                        .data(null)
                        .message(ErrorCode.SQL_ERROR.getMessage())
                        .build()
        );
    }

    @ExceptionHandler
    public ResponseEntity<ApiResponse<Object>> handleAppException(AppException ex) {
        return ResponseEntity.badRequest().body(
                ApiResponse.builder()
                        .success(false)
                        .data(null)
                        .message(ex.getErrorCode().getMessage())
                        .build()
        );
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ResponseEntity<ApiResponse<Object>> handleValidationExceptions(MethodArgumentNotValidException ex) {
        // gom tất cả lỗi field thành 1 chuỗi
        String errors = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(DefaultMessageSourceResolvable::getDefaultMessage)
                .collect(Collectors.joining("; "));

        return ResponseEntity.badRequest().body(
                ApiResponse.builder()
                        .success(false)
                        .data(null)
                        .message(errors)
                        .build()
        );
    }
}