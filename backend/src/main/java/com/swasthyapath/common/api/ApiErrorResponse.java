package com.swasthyapath.common.api;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.Instant;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record ApiErrorResponse(
        int status,
        String error,
        String message,
        String path,
        Instant timestamp,
        List<ValidationErrorDetail> errors
) {
    public static ApiErrorResponse of(int status, String error, String message, String path) {
        return new ApiErrorResponse(status, error, message, path, Instant.now(), List.of());
    }

    public static ApiErrorResponse of(int status, String error, String message, String path, List<ValidationErrorDetail> errors) {
        return new ApiErrorResponse(status, error, message, path, Instant.now(), errors != null ? errors : List.of());
    }
}
