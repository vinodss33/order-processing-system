package com.peersland.orderprocessing.dto;

import lombok.Builder;
import lombok.Data;

import java.time.Instant;

/**
 * Structured error response returned by the API for all error scenarios.
 */
@Data
@Builder
public class ErrorResponse {
    private Instant timestamp;
    private int status;
    private String error;
    private String message;
}
