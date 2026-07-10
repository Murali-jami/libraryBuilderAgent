package com.xius.librarybuilder.exception;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(RuntimeException.class)
    public Map<String, Object> handleRuntimeException(
            RuntimeException ex) {

        Map<String, Object> response = new LinkedHashMap<>();

        response.put(
                "status",
                "VALIDATION_ERROR");

        response.put(
                "message",
                ex.getMessage());

        return response;
    }

    @ExceptionHandler(com.xius.librarybuilder.exception.WorkflowCancelledException.class)
    public Map<String, Object> handleCancelled(
            com.xius.librarybuilder.exception.WorkflowCancelledException ex) {

        Map<String, Object> response = new LinkedHashMap<>();

        response.put(
                "status",
                "CANCELLED");

        response.put(
                "message",
                ex.getMessage());

        return response;
    }

    @ExceptionHandler(GuardrailException.class)
    public Map<String, Object> handleGuardrail(
            GuardrailException ex) {

        Map<String, Object> response = new LinkedHashMap<>();

        response.put(
                "status",
                "VALIDATION_ERROR");

        response.put(
                "message",
                ex.getMessage());

        return response;
    }

    @ExceptionHandler(SessionNotFoundException.class)
    public Map<String, Object> handleSession(
            SessionNotFoundException ex) {

        Map<String, Object> response = new LinkedHashMap<>();

        response.put(
                "status",
                "SESSION_NOT_FOUND");

        response.put(
                "message",
                ex.getMessage());

        return response;
    }

    @ExceptionHandler(WorkflowExecutionException.class)
    public Map<String, Object> handleWorkflow(
            WorkflowExecutionException ex) {

        Map<String, Object> response = new LinkedHashMap<>();

        response.put(
                "status",
                "EXECUTION_ERROR");

        response.put(
                "message",
                ex.getMessage());

        return response;
    }

    @ExceptionHandler(
        Exception.class)
public Map<String,Object> handleGeneric(
        Exception ex) {

    Map<String,Object> response =
            new LinkedHashMap<>();

    response.put(
            "status",
            "ERROR");

    response.put(
            "message",
            ex.getMessage());

    return response;
}
}