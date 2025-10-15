package com.bddtool.adapter.in.web;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

/**
 * GlobalExceptionHandler
 * 
 * 全域異常處理器，統一處理 REST API 的異常。
 * 這是 Adapter Layer 的一部分，負責將異常轉換為標準的 HTTP 回應。
 * 
 * 遵循六角形架構原則：
 * - 使用 Spring 註解（@RestControllerAdvice）
 * - 將領域異常轉換為 HTTP 回應
 * - 提供一致的錯誤格式
 * 
 * 處理的異常類型：
 * - 驗證異常（@Valid）
 * - 參數類型異常
 * - JSON 解析異常
 * - 一般異常
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final DateTimeFormatter ISO_FORMATTER = 
        DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");

    /**
     * 錯誤回應 DTO
     * 
     * 統一的錯誤回應格式
     */
    public record ErrorResponse(
        String error,
        String message,
        String timestamp,
        String path,
        Map<String, String> details
    ) {
        /**
         * 創建錯誤回應
         * 
         * @param error 錯誤類型
         * @param message 錯誤訊息
         * @param path 請求路徑
         * @return ErrorResponse
         */
        public static ErrorResponse of(String error, String message, String path) {
            return new ErrorResponse(
                error,
                message,
                LocalDateTime.now().format(ISO_FORMATTER),
                path,
                null
            );
        }

        /**
         * 創建帶詳細資訊的錯誤回應
         * 
         * @param error 錯誤類型
         * @param message 錯誤訊息
         * @param path 請求路徑
         * @param details 詳細資訊
         * @return ErrorResponse
         */
        public static ErrorResponse of(
            String error, 
            String message, 
            String path,
            Map<String, String> details
        ) {
            return new ErrorResponse(
                error,
                message,
                LocalDateTime.now().format(ISO_FORMATTER),
                path,
                details
            );
        }
    }

    /**
     * 處理驗證異常
     * 
     * 當 @Valid 驗證失敗時觸發
     * 
     * @param ex MethodArgumentNotValidException
     * @return 400 Bad Request
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationException(
        MethodArgumentNotValidException ex
    ) {
        Map<String, String> errors = new HashMap<>();
        
        ex.getBindingResult().getAllErrors().forEach(error -> {
            String fieldName = ((FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();
            errors.put(fieldName, errorMessage);
        });

        ErrorResponse response = ErrorResponse.of(
            "VALIDATION_ERROR",
            "請求參數驗證失敗",
            ex.getBindingResult().getObjectName(),
            errors
        );

        return ResponseEntity
            .status(HttpStatus.BAD_REQUEST)
            .body(response);
    }

    /**
     * 處理 IllegalArgumentException
     * 
     * 通常是業務邏輯驗證失敗
     * 
     * @param ex IllegalArgumentException
     * @return 400 Bad Request
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> handleIllegalArgumentException(
        IllegalArgumentException ex
    ) {
        ErrorResponse response = ErrorResponse.of(
            "INVALID_ARGUMENT",
            ex.getMessage() != null ? ex.getMessage() : "參數無效",
            "unknown"
        );

        return ResponseEntity
            .status(HttpStatus.BAD_REQUEST)
            .body(response);
    }

    /**
     * 處理參數類型不匹配異常
     * 
     * 例如：期望 Long 但收到字串
     * 
     * @param ex MethodArgumentTypeMismatchException
     * @return 400 Bad Request
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponse> handleTypeMismatchException(
        MethodArgumentTypeMismatchException ex
    ) {
        String message = String.format(
            "參數 '%s' 的值 '%s' 無法轉換為 %s 類型",
            ex.getName(),
            ex.getValue(),
            ex.getRequiredType() != null ? ex.getRequiredType().getSimpleName() : "未知"
        );

        ErrorResponse response = ErrorResponse.of(
            "TYPE_MISMATCH",
            message,
            ex.getName()
        );

        return ResponseEntity
            .status(HttpStatus.BAD_REQUEST)
            .body(response);
    }

    /**
     * 處理 JSON 解析異常
     * 
     * 當請求 Body 的 JSON 格式不正確時觸發
     * 
     * @param ex HttpMessageNotReadableException
     * @return 400 Bad Request
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleJsonParseException(
        HttpMessageNotReadableException ex
    ) {
        String message = "JSON 格式不正確";
        
        if (ex.getMessage() != null && ex.getMessage().contains("Required request body is missing")) {
            message = "請求 Body 不能為空";
        }

        ErrorResponse response = ErrorResponse.of(
            "JSON_PARSE_ERROR",
            message,
            "request-body"
        );

        return ResponseEntity
            .status(HttpStatus.BAD_REQUEST)
            .body(response);
    }

    /**
     * 處理 NullPointerException
     * 
     * 通常是程式錯誤，應該避免
     * 
     * @param ex NullPointerException
     * @return 500 Internal Server Error
     */
    @ExceptionHandler(NullPointerException.class)
    public ResponseEntity<ErrorResponse> handleNullPointerException(
        NullPointerException ex
    ) {
        ErrorResponse response = ErrorResponse.of(
            "NULL_POINTER_ERROR",
            "伺服器內部錯誤：發生空指標異常",
            "unknown"
        );

        // 在開發環境可以記錄詳細的堆疊追蹤
        // log.error("NullPointerException occurred", ex);

        return ResponseEntity
            .status(HttpStatus.INTERNAL_SERVER_ERROR)
            .body(response);
    }

    /**
     * 處理一般異常
     * 
     * 捕捉所有未被特定處理的異常
     * 
     * @param ex Exception
     * @return 500 Internal Server Error
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGeneralException(
        Exception ex
    ) {
        ErrorResponse response = ErrorResponse.of(
            "INTERNAL_ERROR",
            "伺服器內部錯誤: " + ex.getMessage(),
            "unknown"
        );

        // 在開發環境可以記錄詳細的堆疊追蹤
        // log.error("Unexpected exception occurred", ex);

        return ResponseEntity
            .status(HttpStatus.INTERNAL_SERVER_ERROR)
            .body(response);
    }

    /**
     * 處理 RuntimeException
     * 
     * 運行時異常的通用處理
     * 
     * @param ex RuntimeException
     * @return 500 Internal Server Error
     */
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<ErrorResponse> handleRuntimeException(
        RuntimeException ex
    ) {
        ErrorResponse response = ErrorResponse.of(
            "RUNTIME_ERROR",
            ex.getMessage() != null ? ex.getMessage() : "運行時錯誤",
            "unknown"
        );

        return ResponseEntity
            .status(HttpStatus.INTERNAL_SERVER_ERROR)
            .body(response);
    }
}
