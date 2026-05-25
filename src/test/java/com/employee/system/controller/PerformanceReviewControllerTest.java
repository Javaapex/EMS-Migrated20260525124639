package com.employee.system.controller;

import com.employee.system.dto.PerformanceReviewDTO;
import com.employee.system.service.PerformanceReviewService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class PerformanceReviewControllerTest {

    @Mock
    private PerformanceReviewService reviewService;

    @InjectMocks
    private PerformanceReviewController performanceReviewController;

    private PerformanceReviewDTO sampleReviewDTO;

    @BeforeEach
    void setUp() {
        sampleReviewDTO = new PerformanceReviewDTO();
        sampleReviewDTO.setId(1L);
        sampleReviewDTO.setEmployeeId(100L);
        sampleReviewDTO.setManagerId(200L);
        sampleReviewDTO.setPeriod("Q1-2024");
        sampleReviewDTO.setScore(4.5);
        sampleReviewDTO.setComments("Excellent performance");
    }

    // Tests for createReview
    @Test
    void createReview_ShouldReturnCreatedStatus_WhenValidDTOProvided() {
        when(reviewService.createReview(any(PerformanceReviewDTO.class))).thenReturn(sampleReviewDTO);

        ResponseEntity<PerformanceReviewDTO> response = performanceReviewController.createReview(sampleReviewDTO);

        assertNotNull(response);
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1L, response.getBody().getId());
        assertEquals(100L, response.getBody().getEmployeeId());
        verify(reviewService, times(1)).createReview(sampleReviewDTO);
    }

    @Test
    void createReview_ShouldReturnCreatedReviewBody_WithAllFields() {
        PerformanceReviewDTO inputDTO = new PerformanceReviewDTO();
        inputDTO.setEmployeeId(101L);
        inputDTO.setManagerId(201L);
        inputDTO.setPeriod("Q2-2024");
        inputDTO.setScore(3.8);
        inputDTO.setComments("Good work");

        PerformanceReviewDTO createdDTO = new PerformanceReviewDTO();
        createdDTO.setId(2L);
        createdDTO.setEmployeeId(101L);
        createdDTO.setManagerId(201L);
        createdDTO.setPeriod("Q2-2024");
        createdDTO.setScore(3.8);
        createdDTO.setComments("Good work");

        when(reviewService.createReview(any(PerformanceReviewDTO.class))).thenReturn(createdDTO);

        ResponseEntity<PerformanceReviewDTO> response = performanceReviewController.createReview(inputDTO);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(2L, response.getBody().getId());
        assertEquals("Q2-2024", response.getBody().getPeriod());
        assertEquals(3.8, response.getBody().getScore());
        assertEquals("Good work", response.getBody().getComments());
    }

    @Test
    void createReview_ShouldCallServiceOnce_AndReturnServiceResult() {
        PerformanceReviewDTO newReview = new PerformanceReviewDTO();
        newReview.setEmployeeId(999L);

        when(reviewService.createReview(newReview)).thenReturn(sampleReviewDTO);

        ResponseEntity<PerformanceReviewDTO> response = performanceReviewController.createReview(newReview);

        verify(reviewService, times(1)).createReview(newReview);
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals(sampleReviewDTO, response.getBody());
    }

    // Tests for getReviewById
    @Test
    void getReviewById_ShouldReturnOkStatus_WhenReviewExists() {
        when(reviewService.getReviewById(1L)).thenReturn(sampleReviewDTO);

        ResponseEntity<PerformanceReviewDTO> response = performanceReviewController.getReviewById(1L);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1L, response.getBody().getId());
        verify(reviewService, times(1)).getReviewById(1L);
    }

    @Test
    void getReviewById_ShouldReturnCorrectReview_ForGivenId() {
        PerformanceReviewDTO review = new PerformanceReviewDTO();
        review.setId(42L);
        review.setEmployeeId(300L);
        review.setPeriod("Q3-2024");
        review.setScore(5.0);

        when(reviewService.getReviewById(42L)).thenReturn(review);

        ResponseEntity<PerformanceReviewDTO> response = performanceReviewController.getReviewById(42L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(42L, response.getBody().getId());