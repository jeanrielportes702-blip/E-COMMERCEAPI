package com.ws101.galit.ecommerceapi.model;

import java.time.LocalDateTime;

import lombok.Data;
import lombok.NoArgsConstructor;
 
/**
 * Standard error response returned by the global exception handler.
 *
 * <p>Provides a consistent structure for all error responses across
 * the API, including a timestamp, HTTP status code, and descriptive message.</p>
 *
 * @author Your Name
 */
@Data
@NoArgsConstructor
public class ErrorResponse {
 
    /** The date and time when the error occurred. */
    private LocalDateTime timestamp;
 
    /** The HTTP status code associated with the error. */
    private int status;
 
    /** A short error label (e.g., "Not Found", "Bad Request"). */
    private String error;
 
    /** A human-readable message describing what went wrong. */
    private String message;
 
    /** The API path that triggered the error. */
    private String path;

    /**
     * Constructs an ErrorResponse with all fields.
     *
     * @param timestamp the error timestamp
     * @param status    the HTTP status code
     * @param error     the error label
     * @param message   the error message
     * @param path      the request path
     */
    public ErrorResponse(LocalDateTime timestamp, int status, String error, String message, String path) {
        this.timestamp = timestamp;
        this.status = status;
        this.error = error;
        this.message = message;
        this.path = path;
    }
}