package com.jaydee.SchoolManagement.exception;

import java.time.LocalDateTime;

import org.springframework.http.HttpStatus;

import com.fasterxml.jackson.annotation.JsonInclude;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiResponse<T> {

	private Boolean success;
    private String message;
    private Integer status;
    private T data;
    private String timestamp;
    private String traceId;
    private String path;
    
    // Success response methods
    public static <T> ApiResponse<T> success(T data, String message, HttpStatus status, String traceId, String path) {
        return ApiResponse.<T>builder()
                .success(true)
                .message(message)
                .status(status.value())
                .data(data)
                .timestamp(LocalDateTime.now().toString())
                .traceId(traceId)
                .path(path)
                .build();
    }
    
    public static <T> ApiResponse<T> success(T data, String message, HttpStatus status) {
        return success(data, message, status, null, null);
    }
    
    // Error response methods
    public static <T> ApiResponse<T> error(String message, String errorCode, HttpStatus status, String traceId, String path) {
        ApiResponse<T> response = ApiResponse.<T>builder()
                .success(false)
                .message(message)
                .status(status.value())
                .timestamp(LocalDateTime.now().toString())
                .traceId(traceId)
                .path(path)
                .build();
        return response;
    }
}
