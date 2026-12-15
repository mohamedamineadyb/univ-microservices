package com.ecommerce.univ.gateway.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Traduit les pannes des services en aval en reponses explicites :
 * aucune instance dans Eureka ("Unable to find instance") ou instance injoignable -> 503.
 */
@RestControllerAdvice
public class GatewayExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GatewayExceptionHandler.class);

    @ExceptionHandler(HttpServerErrorException.class)
    public ResponseEntity<Map<String, Object>> handleUpstream(HttpServerErrorException ex, HttpServletRequest req) {
        log.warn("Service en aval indisponible pour {} : {}", req.getRequestURI(), ex.getMessage());
        return body(HttpStatus.valueOf(ex.getStatusCode().value()), ex.getStatusText(), req);
    }

    @ExceptionHandler(ResourceAccessException.class)
    public ResponseEntity<Map<String, Object>> handleUnreachable(ResourceAccessException ex, HttpServletRequest req) {
        log.warn("Service en aval injoignable pour {} : {}", req.getRequestURI(), ex.getMessage());
        return body(HttpStatus.SERVICE_UNAVAILABLE, "Service injoignable", req);
    }

    private static ResponseEntity<Map<String, Object>> body(HttpStatus status, String message, HttpServletRequest req) {
        Map<String, Object> b = new LinkedHashMap<>();
        b.put("timestamp", LocalDateTime.now().toString());
        b.put("status", status.value());
        b.put("error", status.getReasonPhrase());
        b.put("message", message);
        b.put("path", req.getRequestURI());
        return ResponseEntity.status(status).body(b);
    }
}
