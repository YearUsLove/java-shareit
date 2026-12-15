package ru.practicum.shareit;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.client.HttpStatusCodeException;

import java.util.Map;

@RestControllerAdvice
public class GatewayErrorHandler {

    @ExceptionHandler(HttpStatusCodeException.class)
    public ResponseEntity<Map<String, Object>> handleHttpStatusCode(HttpStatusCodeException e) {
        return ResponseEntity.status(e.getStatusCode())
                .body(Map.of("error", e.getResponseBodyAsString()));
    }
}
