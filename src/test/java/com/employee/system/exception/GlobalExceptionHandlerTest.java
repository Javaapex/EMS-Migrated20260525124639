package com.employee.system.exception;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.context.request.WebRequest;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class GlobalExceptionHandlerTest {

    @InjectMocks
    private GlobalExceptionHandler globalExceptionHandler;

    @Mock
    private WebRequest webRequest;

    @BeforeEach
    void setUp() {
        when(webRequest.getDescription(false)).thenReturn("uri=/api/test");
    }

    // ===================== handleRuntimeException Tests =====================

    @Test
    void handleRuntimeException_shouldReturnNotFoundStatus() {
        RuntimeException ex = new RuntimeException("Resource not found");

        ResponseEntity<ErrorResponse> response = globalExceptionHandler.handleRuntimeException(ex, webRequest);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    @Test
    void handleRuntimeException_shouldReturnCorrectErrorResponseBody() {
        RuntimeException ex = new RuntimeException("Employee not found");

        ResponseEntity<ErrorResponse> response = globalExceptionHandler.handleRuntimeException(ex, webRequest);

        assertNotNull(response.getBody());
        ErrorResponse body = response.getBody();
        assertEquals(404, body.getStatus());
        assertEquals("Resource Not Found", body.getError());
        assertEquals("Employee not found", body.getMessage());
        assertEquals("/api/test", body.getPath());
        assertNotNull(body.getTimestamp());
    }

    @Test
    void handleRuntimeException_shouldStripUriPrefixFromPath() {
        when(webRequest.getDescription(false)).thenReturn("uri=/api/employees/1");
        RuntimeException ex = new RuntimeException("Not found");

        ResponseEntity<ErrorResponse> response = globalExceptionHandler.handleRuntimeException(ex, webRequest);

        assertNotNull(response.getBody());
        assertEquals("/api/employees/1", response.getBody().getPath());
    }

    @Test
    void handleRuntimeException_shouldHandleNullMessage() {
        RuntimeException ex = new RuntimeException((String) null);

        ResponseEntity<ErrorResponse> response = globalExceptionHandler.handleRuntimeException(ex, webRequest);

        assertNotNull(response.getBody());
        assertNull(response.getBody().getMessage());
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    @Test
    void handleRuntimeException_shouldSetTimestampToNonNull() {
        RuntimeException ex = new RuntimeException("Some error");

        ResponseEntity<ErrorResponse> response = globalExceptionHandler.handleRuntimeException(ex, webRequest);

        assertNotNull(response.getBody());
        assertNotNull(response.getBody().getTimestamp());
    }

    // ===================== handleIllegalArgumentException Tests =====================

    @Test
    void handleIllegalArgumentException_shouldReturnBadRequestStatus() {
        IllegalArgumentException ex = new IllegalArgumentException("Invalid argument");

        ResponseEntity<ErrorResponse> response = globalExceptionHandler.handleIllegalArgumentException(ex, webRequest);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    @Test
    void handleIllegalArgumentException_shouldReturnCorrectErrorResponseBody() {
        IllegalArgumentException ex = new IllegalArgumentException("Invalid employee ID");

        ResponseEntity<ErrorResponse> response = globalExceptionHandler.handleIllegalArgumentException(ex, webRequest);

        assertNotNull(response.getBody());
        ErrorResponse body = response.getBody();
        assertEquals(400, body.getStatus());
        assertEquals("Bad Request", body.getError());
        assertEquals("Invalid employee ID", body.getMessage());
        assertEquals("/api/test", body.getPath());
        assertNotNull(body.getTimestamp());
    }

    @Test
    void handleIllegalArgumentException_shouldStripUriPrefixFromPath() {
        when(webRequest.getDescription(false)).thenReturn("uri=/api/employees");
        IllegalArgumentException ex = new IllegalArgumentException("Bad input");

        ResponseEntity<ErrorResponse> response = globalExceptionHandler.handleIllegalArgumentException(ex, webRequest);

        assertNotNull(response.getBody());
        assertEquals("/api/employees", response.getBody().getPath());
    }

    @Test
    void handleIllegalArgumentException_shouldHandleNullMessage() {
        IllegalArgumentException ex = new IllegalArgumentException((String) null);

        ResponseEntity<ErrorResponse> response = globalExceptionHandler.handleIllegalArgumentException(ex, webRequest);

        assertNotNull(response.getBody());
        assertNull(response.getBody().getMessage());
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    @Test
    void handleIllegalArgumentException_shouldSetTimestampToNonNull() {
        IllegalArgumentException ex = new IllegalArgumentException("Some bad argument");

        ResponseEntity<ErrorResponse> response = globalExceptionHandler.handleIllegalArgumentException(ex, webRequest);

        assertNotNull(response.getBody());
        assertNotNull(response.getBody().getTimestamp());
    }

    // ===================== handleGlobalException Tests =====================

    @Test
    void handleGlobalException_shouldReturnInternalServerErrorStatus() {
        Exception ex = new Exception("Unexpected error");

        ResponseEntity<ErrorResponse> response = globalExceptionHandler.handleGlobalException(ex, webRequest);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
    }

    @Test
    void handleGlobalException_shouldReturnCorrectErrorResponseBody() {
        Exception ex = new Exception