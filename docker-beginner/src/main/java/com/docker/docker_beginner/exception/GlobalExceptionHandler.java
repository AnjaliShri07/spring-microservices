package com.docker.docker_beginner.exception;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import org.springframework.context.MessageSourceResolvable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;

import java.util.Objects;
import java.util.stream.Stream;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<UserJsonResponse> handleConstraintViolationException(
            ConstraintViolationException exception) {
        return badRequest(exception.getConstraintViolations().stream()
                .map(ConstraintViolation::getMessage)
                .collect(Collectors.joining("; ")));
    }

    @ExceptionHandler(HandlerMethodValidationException.class)
    public ResponseEntity<UserJsonResponse> handleHandlerMethodValidationException(
            HandlerMethodValidationException exception) {
        Stream<String> parameterMessages = exception.getParameterValidationResults().stream()
                .flatMap(result -> result.getResolvableErrors().stream())
                .map(MessageSourceResolvable::getDefaultMessage);
        Stream<String> crossParameterMessages = exception.getCrossParameterValidationResults().stream()
                .map(MessageSourceResolvable::getDefaultMessage);
        return badRequest(joinMessages(Stream.concat(parameterMessages, crossParameterMessages)));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<UserJsonResponse> handleMethodArgumentNotValidException(
            MethodArgumentNotValidException exception) {
        return badRequest(joinMessages(exception.getBindingResult().getAllErrors().stream()
                .map(MessageSourceResolvable::getDefaultMessage)));
    }

    private String joinMessages(Stream<String> messages) {
        String message = messages.filter(Objects::nonNull)
                .collect(Collectors.joining("; "));
        return message.isBlank() ? "Request validation failed" : message;
    }

    private ResponseEntity<UserJsonResponse> badRequest(String message) {
        return ResponseEntity.badRequest()
                .body(new UserJsonResponse("VALIDATION_ERROR", message));
    }
}
