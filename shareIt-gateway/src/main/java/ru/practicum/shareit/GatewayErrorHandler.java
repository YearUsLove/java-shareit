package ru.practicum.shareit;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.client.HttpStatusCodeException;

import java.nio.charset.StandardCharsets;

@RestControllerAdvice
public class GatewayErrorHandler {

    @ExceptionHandler(HttpStatusCodeException.class)
    public ResponseEntity<byte[]> handleHttpStatusCode(HttpStatusCodeException e) {
        byte[] body = e.getResponseBodyAsString().getBytes(StandardCharsets.UTF_8);
        return ResponseEntity.status(e.getStatusCode())
                .contentType(MediaType.APPLICATION_JSON)
                .contentLength(body.length)
                .body(body);
    }
}
