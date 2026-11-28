package com.example.library.controller;
import org.springframework.http.*;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.Map;
@RestControllerAdvice
public class ApiExceptionHandler {
 @ExceptionHandler(ResponseStatusException.class) ResponseEntity<?> status(ResponseStatusException e){
  return ResponseEntity.status(e.getStatusCode()).body(Map.of("message",e.getReason()==null?"Request failed":e.getReason()));
 }
 @ExceptionHandler(MethodArgumentNotValidException.class) ResponseEntity<?> invalid(MethodArgumentNotValidException e){
  return ResponseEntity.badRequest().body(Map.of("message","Please check the submitted fields."));
 }
 @ExceptionHandler(Exception.class) ResponseEntity<?> other(Exception e){
  return ResponseEntity.status(500).body(Map.of("message","An unexpected server error occurred."));
 }
}
