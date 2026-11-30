package edu.yeditepe.comp301.vehicle.error;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.*;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import java.time.Instant;
import java.util.*;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(NotFoundException.class)
    ResponseEntity<Map<String,Object>> notFound(NotFoundException e) { return response(HttpStatus.NOT_FOUND, e.getMessage()); }
    @ExceptionHandler(ConflictException.class)
    ResponseEntity<Map<String,Object>> conflict(ConflictException e) { return response(HttpStatus.CONFLICT, e.getMessage()); }
    @ExceptionHandler(InventoryUnavailableException.class)
    ResponseEntity<Map<String,Object>> unavailable(InventoryUnavailableException e) { return response(HttpStatus.SERVICE_UNAVAILABLE, e.getMessage()); }
    @ExceptionHandler({MethodArgumentNotValidException.class, org.springframework.http.converter.HttpMessageNotReadableException.class})
    ResponseEntity<Map<String,Object>> badRequest(Exception e) { return response(HttpStatus.BAD_REQUEST, "Invalid request data"); }
    @ExceptionHandler(DataIntegrityViolationException.class)
    ResponseEntity<Map<String,Object>> integrity(DataIntegrityViolationException e) { return response(HttpStatus.CONFLICT, "Request conflicts with existing data"); }
    private ResponseEntity<Map<String,Object>> response(HttpStatus status, String message) {
        return ResponseEntity.status(status).body(Map.of("timestamp", Instant.now().toString(), "status", status.value(), "error", status.getReasonPhrase(), "message", message));
    }
}
