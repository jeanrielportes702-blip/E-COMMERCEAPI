package com.ws101.galit.ecommerceapi.controller;

import java.time.LocalDateTime;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.ws101.galit.ecommerceapi.model.ErrorResponse;
import com.ws101.galit.ecommerceapi.model.ProductNotFoundException;

import jakarta.servlet.http.HttpServletRequest;

/**
 * Global exception handler for the e-commerce API.
 *
 * <p>Intercepts exceptions thrown by any {@code @RestController} and converts
 * them into consistent {@link ErrorResponse} payloads with appropriate HTTP
 * status codes. Centralising error handling here keeps controller methods clean.</p>
 *
 * @author Your Name
 * @see ErrorResponse
 * @see ProductNotFoundException
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Handles {@link ProductNotFoundException}, returning a 404 response.
     *
     * @param ex      the exception carrying the "not found" message
     * @param request the current HTTP request (used to extract the path)
     * @return {@code 404 Not Found} with an {@link ErrorResponse} body
     */
    @ExceptionHandler(ProductNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleProductNotFound(
            ProductNotFoundException ex, HttpServletRequest request) {

        var error = new ErrorResponse(
                LocalDateTime.now(),
                HttpStatus.NOT_FOUND.value(),
                "Not Found",
                ex.getMessage(),
                request.getRequestURI()
        );

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
    }

    /**
     * Handles {@link IllegalArgumentException}, returning a 400 response.
     *
     * <p>Triggered by failed input validation in the controller or service layer.</p>
     *
     * @param ex      the exception carrying the validation message
     * @param request the current HTTP request
     * @return {@code 400 Bad Request} with an {@link ErrorResponse} body
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> handleBadRequest(
            IllegalArgumentException ex, HttpServletRequest request) {

        var error = new ErrorResponse(
                LocalDateTime.now(),
                HttpStatus.BAD_REQUEST.value(),
                "Bad Request",
                ex.getMessage(),
                request.getRequestURI()
        );

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }

    /**
     * Catch-all handler for any unhandled {@link Exception}, returning a 500 response.
     *
     * <p>Prevents raw stack traces from leaking to API consumers.</p>
     *
     * @param ex      the unhandled exception
     * @param request the current HTTP request
     * @return {@code 500 Internal Server Error} with an {@link ErrorResponse} body
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGenericException(
            Exception ex, HttpServletRequest request) {

        var error = new ErrorResponse(
                LocalDateTime.now(),
                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                "Internal Server Error",
                "An unexpected error occurred. Please try again later.",
                request.getRequestURI()
        );

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
    }
}