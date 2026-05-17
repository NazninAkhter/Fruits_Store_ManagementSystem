package com.fruitsstore.dto.response;

import org.springframework.http.HttpStatus;
import java.time.LocalDateTime;

public class ApiResponse<T> {

    private boolean success;
    private String message;
    private T data;
    private HttpStatus status;
    private LocalDateTime timestamp;


    public ApiResponse() {}


    public ApiResponse(boolean success, String message, T data, HttpStatus status, LocalDateTime timestamp) {
        this.success = success;
        this.message = message;
        this.data = data;
        this.status = status;
        this.timestamp = timestamp;
    }

    public boolean isSuccess() { return success; }
    public String getMessage() { return message; }
    public T getData() { return data; }
    public HttpStatus getStatus() { return status; }
    public LocalDateTime getTimestamp() { return timestamp; }


    public void setSuccess(boolean success) { this.success = success; }
    public void setMessage(String message) { this.message = message; }
    public void setData(T data) { this.data = data; }
    public void setStatus(HttpStatus status) { this.status = status; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }


    public static <T> ApiResponse<T> success(T data, String msg) {
        return new ApiResponse<>(true, msg, data, HttpStatus.OK, LocalDateTime.now());
    }

    public static <T> ApiResponse<T> error(String msg, HttpStatus status) {
        return new ApiResponse<>(false, msg, null, status, LocalDateTime.now());
    }


    public static <T> ApiResponseBuilder<T> builder() {
        return new ApiResponseBuilder<>();
    }

    public static class ApiResponseBuilder<T> {
        private boolean success;
        private String message;
        private T data;
        private HttpStatus status;
        private LocalDateTime timestamp;

        public ApiResponseBuilder<T> success(boolean success) { this.success = success; return this; }
        public ApiResponseBuilder<T> message(String message) { this.message = message; return this; }
        public ApiResponseBuilder<T> data(T data) { this.data = data; return this; }
        public ApiResponseBuilder<T> status(HttpStatus status) { this.status = status; return this; }
        public ApiResponseBuilder<T> timestamp(LocalDateTime timestamp) { this.timestamp = timestamp; return this; }

        public ApiResponse<T> build() {
            return new ApiResponse<>(success, message, data, status,
                    timestamp != null ? timestamp : LocalDateTime.now());
        }
    }

    @Override
    public String toString() {
        return "ApiResponse{" +
                "success=" + success +
                ", message='" + message + '\'' +
                ", data=" + data +
                ", status=" + status +
                ", timestamp=" + timestamp +
                '}';
    }
}