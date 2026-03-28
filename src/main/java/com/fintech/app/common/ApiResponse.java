package com.fintech.app.common;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ApiResponse<T> {

    private String status;
    private String message;
    private T data;
    private LocalDateTime timestamp;
    private Integer statusCode;

    public static <T> ApiResponse<T> success(T data, String message, Integer statusCode) {
        return new ApiResponse<>("SUCCESS", message, data, LocalDateTime.now(), statusCode);
    }


    public static <T> ApiResponse<T> error(String message, Integer statusCode) {
        return new ApiResponse<>("ERROR", message, null, LocalDateTime.now(), statusCode);
    }

    public static <T> ApiResponse<T> success(T data, String message) {
        return success(data, message, 200);
    }

    public static <T> ApiResponse<T> error(String message) {
        return error(message, 400);
    }
}