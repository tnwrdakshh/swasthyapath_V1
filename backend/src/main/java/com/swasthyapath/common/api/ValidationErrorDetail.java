package com.swasthyapath.common.api;

public record ValidationErrorDetail(
        String field,
        Object rejectedValue,
        String message
) {}
